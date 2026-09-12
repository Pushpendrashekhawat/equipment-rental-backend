# Supplier Matching Algorithm

## Part 1 — Functional Overview

### What it does

When a rental lead comes in, the system automatically finds the most suitable suppliers — starting from the closest and expanding outward until enough candidates are found. The goal is to replace the manual ops workflow of searching spreadsheets, calling suppliers one by one, and expanding the search when local suppliers don't respond.

### When matching starts

| Lead source | When matching runs |
|---|---|
| Admin creates a lead (`/admin/create`) | Immediately — admin-created leads are treated as pre-qualified |
| Renter creates a lead (`/create`) | Only after ops marks it QUALIFIED via the qualify API |
| Scheduler catch-up | Every 15 minutes — picks up qualified leads that haven't been matched yet |

### The search strategy

Matching works in **rounds**. Each round finds up to **10 suppliers** (configurable) and sends them the lead. If not enough suppliers quote within **2 hours**, the search automatically expands.

#### Round 1 — closest + exact match

The system searches for suppliers who:

- Own the **exact equipment** the customer requested (e.g. Hyundai 210 excavator)
- Have **enough quantity** (e.g. if the lead needs 3 units, only suppliers with 3+ qualify)
- Are **verified** and active on the platform
- Are located **as close as possible** to the jobsite

Geography expands progressively within the same round to fill the batch of 10:

```
Same pincode → Same city → Same state → Border states → Anywhere in India
```

The search stops as soon as 10 eligible suppliers are found, even if it hasn't reached the farthest ring.

#### Round 2 — relax equipment and quantity

If the first batch doesn't yield enough quotes after 2 hours, the system automatically:

- Opens the search to **other models in the same capacity range** (e.g. if the lead asked for Hyundai 210, now Komatsu PC200, CAT 320, etc. also qualify — as long as they're in the product's capacity band)
- Allows suppliers with **fewer units than requested** (partial quantity), though full-quantity suppliers are still ranked first
- Continues expanding geographically if needed

#### Round 3+ — keep expanding (until park)

Subsequent rounds continue searching for new (not previously matched) suppliers. The same relaxation rules apply. **Automatic** matching stops when any of these is true:

- Ops **accepts** a quote on the item (`QUOTE_ACCEPTED`). Submitted quotes never park matching — more quotes is better.
- A pass maps **0** new suppliers and the search has already reached **NATIONAL** (`NO_SUPPLIERS_FOUND`) — parked by the **system**, not by ops
- `matchRound` reaches `app.matching.max-auto-expand-rounds` (default **5**) (`MAX_AUTO_ROUNDS`) — also a **system** park
- Ops marks the lead non-qualified (`NON_QUALIFIED`)
- The lead/item is cancelled / fulfilled / accepted

`QUOTES_RECEIVED` is a **legacy** stop reason only. Scheduler / expand clears it so matching can resume. It is not written by current quote-submit.

Empty passes still increment `matchRound` but do **not** set `lastMatchedAt`. They no longer retry forever: once NATIONAL + 0 mapped, auto-matching is parked.

### What suppliers see

Matched suppliers see the lead in their portal (`/supplier/all`). They can view lead details and submit a quote. Auto-matching keeps running after quotes are received so additional suppliers can still quote. It parks when ops accepts a quote (`QUOTE_ACCEPTED`); ops expand does not unpark that reason.

### Ops controls

| Action | API | What it does |
|---|---|---|
| Qualify a lead | `POST /{leadId}/qualify` | Marks lead QUALIFIED and runs initial matching (per-item results; idempotent if `matchRound > 0`) |
| Force expand | `POST /items/{leadItemId}/expand-match` | Clears system park, then runs one more match pass from the **last round/ring** (does not reset to round 0). Requires `QUALIFIED` or `UNDER_NEGOTIATION` |
| Manual assign | `POST /items/{leadItemId}/assign-supplier` | Maps a specific supplier (`matchRound` null on the mapping). **Does not** clear system park — auto-matching stays stopped |
| Admin update rematch | Admin update lead API | Match-critical field change: reset round/ring, clear park, rematch keeping existing mappings |

Ops action responses use `MatchActionResponse`: parent `leadId` / `leadStatus` / `message`, plus `items[]` of `MatchItemResult` (per lead item: mappedCount, matchRound, geoRing, brandRelaxed, matchingStopped, matchingStopReason, message).

**System park vs ops:** `NO_SUPPLIERS_FOUND` and `MAX_AUTO_ROUNDS` mean the **matcher** stopped auto-expand. They are independent of Assign. Ops mappings can exist while the item remains parked.

### Ranking within each round

When multiple suppliers qualify, they're ordered by preference:

1. **Closer geography first** — same pincode beats same city, which beats same state, etc.
2. **Exact model match first** — if the lead specified a brand/model, exact matches rank above alternatives
3. **Year preference match** — if `preferredYear` is set, matching manufacturing years rank above non-matches (never a hard exclude)
4. **Full quantity first** — suppliers with enough units rank above partial-quantity suppliers
5. **Capacity closeness** — equipment closer to the **effective** demand target (`exactCapacity` if set, else Product band mid-point) scores higher
6. **Currently available** — suppliers who marked equipment as available get a small boost

### What "border states" means

When the search expands beyond the jobsite's state, it first looks in **neighbouring states** before going national. For example:

- Lead in **Haryana** → first expands to Delhi, Rajasthan, Uttar Pradesh, Punjab, Himachal Pradesh
- Lead in **Maharashtra** → first expands to Madhya Pradesh, Gujarat, Karnataka, Telangana, Chhattisgarh, Goa

The full border-state map is maintained in `matching-rules.json` and can be updated without code changes.

### Location fallback

The system uses the supplier's **equipment location** when available. If that's missing or outdated, it falls back to the **supplier's registered business address**. This reflects the reality that suppliers typically have fleet near their base, even if the equipment-level location isn't maintained.

---

## Part 2 — Technical Reference

### Architecture

```
LeadsController                    SupplierMatchingSchedulerService
  │                                  │
  ├─ POST /{leadId}/qualify          ├─ @Scheduled (every 15 min)
  ├─ POST /items/{id}/expand-match   │  checks shouldAutoExpand()
  ├─ POST /items/{id}/assign         │  for each eligible lead item
  │                                  │
  └──────────┬───────────────────────┘
             │
      LeadServiceImpl
             │
      LeadSupplierMatchingService.runMatch(leadItemId, forceExpand, bypassQuoteStop)
             │
             ├─ Gate checks (status QUALIFIED/UNDER_NEGOTIATION, deleted, quotes)
             ├─ Determine round rules (qty hard/soft, brand strict/relaxed)
             ├─ findAndRankCandidates() ─── MatchingGeoHelper
             │    ├─ Product required → MasterEquipment list
             │    │    (empty → fallback by subcategory + capacity range; still empty = no match)
             │    ├─ Capacity filter:
             │    │    • exactCapacity set → hard gate to that exact capacity (min=max)
             │    │    • else Product.min/max band
             │    ├─ Brand preference filter (round 1 only)
             │    ├─ DB query per master → SupplierEquipment
             │    │    (verified supplier, optional verified equipment, qty, availability)
             │    ├─ Classify each into GeoRing (PINCODE → NATIONAL)
             │    └─ Score and rank
             ├─ selectBatch() — take top 10 unused, within current max ring
             ├─ Expand rings in-run if batch < 10
             ├─ Persist LeadItemMapping rows + update LeadItem state
             └─ Park auto-matching if NATIONAL+0 mapped, or auto round cap hit

Admin create / rematch submit async match via runAfterCommit() so the lead transaction
is visible before @Async matching loads the lead item.
```

### Key classes

| Class | Purpose |
|---|---|
| `LeadSupplierMatchingService` | Core algorithm: `runMatch()`, `findAndRankCandidates()`, `selectBatch()`, `rematchLeadItemKeepingMappings()` |
| `MatchingGeoHelper` | Geo ring classification, state normalization, capacity range checks, brand matching |
| `MatchingProperties` | All configurable knobs (`@ConfigurationProperties(prefix = "app.matching")`) |
| `MatchingRulesLoader` | Loads `matching-rules.json` at startup (border states, state aliases) |
| `SupplierMatchingSchedulerService` | 15-min SLA expansion scheduler |
| `LeadItemMatchLock` | In-memory per-lead-item lock to prevent concurrent match runs |
| `GeoRing` | Enum: `PINCODE → CITY → STATE → BORDER_STATES → NATIONAL` |

### Configuration (`application.properties`)

| Property | Default | Meaning |
|---|---|---|
| `app.matching.max-matched-supplier-count` | `10` | Suppliers per round |
| `app.matching.min-quotes-required` | `1` | **Unused.** Not a matching stop or cap. Receiving quotes never parks auto-match. |
| `app.matching.response-timeout-hours` | `2` | Hours before auto-expand |
| `app.matching.verified-suppliers-only` | `true` | Only verified suppliers in auto-match |
| `app.matching.verified-equipment-only` | `false` | When true, only `supplierEquipment.isVerified=true` |
| `app.matching.require-live-availability` | `false` | Treat availability as soft (stale data) |
| `app.matching.relax-quantity-from-round` | `2` | Round at which partial qty is allowed |
| `app.matching.relax-brand-from-round` | `2` | Round at which exact model opens to capacity range |
| `app.matching.max-auto-expand-rounds` | `5` | Auto park when `matchRound` reaches this cap (ops Expand is not capped) |
| `app.matching.rules-resource` | `classpath:matching-rules.json` | Border states and aliases |

### Data model

**LeadItem** (match state fields):

| Field | Purpose |
|---|---|
| `product` | **Required** catalog product (capacity band). Matching loads candidates via `MasterEquipment` linked to this product |
| `exactCapacity` | Optional exact demand. When set, capacity filter is **exact** (`min=max=exactCapacity`), not the product band |
| `exactCapacityUnit` | Unit for exact demand; falls back to product unit when null |
| `matchRound` | Current round number (0 = never matched) |
| `currentGeoRing` | Farthest ring reached so far |
| `lastMatchedAt` | When the last successful batch was created (drives 2h SLA) |
| `brandPreferenceRelaxed` | Whether exact model has been opened to capacity range |
| `matchingStopped` | True when auto-expand is parked (quote accepted, system exhaust/cap, or non-qualified) |
| `matchingStopReason` | `QUOTE_ACCEPTED` / `NO_SUPPLIERS_FOUND` / `MAX_AUTO_ROUNDS` / `NON_QUALIFIED` (`QUOTES_RECEIVED` legacy only) |
| `preferredBrand` | Optional renter brand preference |
| `preferredModel` | Optional renter model preference |
| `preferredYear` | Optional year preference (`2020` / `2020+` / `2018-2022`) — ranking only |
| `masterEquipment` | Optional linked catalog model (unique brand+model resolve under product) |

**LeadItemMapping** (per supplier match):

| Field | Purpose |
|---|---|
| `matchScore` | Ranking score (higher = better; for debugging) |
| `matchRound` | Which round created this mapping |
| `geoRing` | Ring the supplier was classified into |
| `notifiedAt` | When the mapping was created (visibility timestamp) |
| `matchedDate` | Same as `notifiedAt` (historical compatibility) |

### Database queries (SupplierEquipmentRepository)

Two variants for the candidate pool query:

- `findEligibleEquipmentByTypeAndQuantity` — hard availability filter
- `findEligibleEquipmentByTypeAndQuantitySoftAvailability` — no availability filter (default)

Both accept:
- `masterEquipment` — the equipment type to match
- `minQuantity` — lead's requested quantity
- `requireMinQuantity` — when `false`, allows `qty < minQuantity`
- `verifiedOnly` — when `true`, requires `supplier.verificationStatus = VERIFIED`
- `verifiedEquipmentOnly` — when `true`, requires `supplierEquipment.isVerified = true`

### Ranking formula

```
rankScore = (NATIONAL.ordinal - ring.ordinal) * 100   // geo dominance
           + exactModelBoost (50 if preferred brand/model / linked master matches)
           + yearBoost (30 if preferredYear matches manufacturingYear)
           + capacityClosenessScore (0-20, closer to exactCapacity or product mid = higher)
           + availabilityBoost (5 if isAvailable = true)
           + quantityBoost (40 if qty >= lead qty, else min(supplierQty, 10))
```

Sort order for tie-breaking:
1. Geo ring (closer first)
2. Exact model match (exact before alternatives)
3. Year preference match (match before non-match)
4. Full quantity (full before partial)
5. Rank score descending

### Expansion triggers

| Trigger | Mechanism |
|---|---|
| Auto (SLA) | Scheduler every 15 min: skip if parked; else `lastMatchedAt + responseTimeoutHours < now` (or never successfully matched) |
| Ops Expand | `forceExpand=true`: **clears** park, continues from last `matchRound` / `currentGeoRing` (bumps ring one step if not already NATIONAL) |
| Ops Assign | Adds mapping; **does not** clear park or change round |
| Admin rematch | Clears park, `matchRound=0`, ring PINCODE, keeps mappings, `bypassQuoteStop=true` |
| System park: no suppliers | Last pass mapped 0 **and** ring is NATIONAL → `NO_SUPPLIERS_FOUND` (scheduler will not retry) |
| System park: round cap | Auto path when `matchRound >= max-auto-expand-rounds` → `MAX_AUTO_ROUNDS` |
| Legacy leftovers | Scheduler parks NATIONAL + `lastMatchedAt` null + `matchRound > 0` without running another match |

### Capacity matching semantics

| Lead item state | Eligibility |
|---|---|
| `exactCapacity` **null** | Master capacity must fall in Product `minCapacity`–`maxCapacity` (same unit) |
| `exactCapacity` **set** | Master capacity must equal that exact value (unit from `exactCapacityUnit` or product) |

Important: product band alone is not enough when exact capacity is set — a 45T machine will not match a lead with `exactCapacity=40` even if both sit under a `40–999` product.

If `findByProduct` returns no masters, matching falls back to subcategory + unit + product min/max (ordered by closeness to `exactCapacity` or band midpoint). Orphan masters (`product_id` null) can be picked up by that fallback; overlapping bands in the same subcategory can also pull masters linked to another product.

### What changes per round

| Dimension | Round 1 | Round 2+ |
|---|---|---|
| Brand/model | Exact only (if preferredBrand/Model or linked master set) | Full product capacity range (subject to exactCapacity filter); exact still ranked first |
| Year | Ranking only (never hard-excludes) | Ranking only |
| Quantity | Hard: `qty >= lead qty` | Soft: partial allowed; full ranked first |
| Geography | Expands within the run to fill batch | Continues from where the last round stopped |
| Already matched | N/A | Excluded (deduped by equipment ID) |

### Concurrency

- `LeadItemMatchLock` prevents concurrent `runMatch` calls for the same lead item (in-memory `ConcurrentHashMap`).
- Runtime exceptions are re-thrown so `@Transactional` rolls back.
- Scheduler uses a 20-minute safety timeout to prevent overlap with the next 15-minute tick.
- `findMatchEligibleItems` uses `LEFT JOIN FETCH li.lead` so the scheduler can call `shouldAutoExpand` without a `LazyInitializationException` (scheduler loop is outside a transaction).
- `runMatch` loads the item via `findByIdWithLeadEagerLoaded`.

### Quote-stop and system-park lifecycle

1. Supplier submits a quote → `onSupplierQuoteSubmitted` sets item `QUOTED` only. Matching is **not** parked. `minQuotesRequired` is unused.
2. Ops accepts a quote → `onSupplierQuoteAccepted` → `parkMatchingOnQuoteAccepted` (`QUOTE_ACCEPTED`). Force-expand does not clear this park.
3. System park (`NO_SUPPLIERS_FOUND` / `MAX_AUTO_ROUNDS`) also sets `matchingStopped` — **auto** expand stops; this is not an ops action
4. Scheduler skips parked items. Legacy `QUOTES_RECEIVED` rows are unparked on expand/scheduler (`clearLegacyQuotesReceivedPark`).
5. Ops Expand clears system parks (not `QUOTE_ACCEPTED`) and runs one more automated pass from last round/ring
6. Ops Assign does not change park flags
7. Admin list/detail GET is read-only — no park migration on GET
8. No email is sent on park — ops see `matchingStopReason` on the admin lead UI

### Files reference

```
src/main/java/com/bidforsure/tools/lead/
├── config/
│   ├── MatchingProperties.java          # All config knobs
│   ├── MatchingRules.java               # POJO for matching-rules.json
│   └── MatchingRulesLoader.java         # Loads rules at startup
├── controllers/
│   └── LeadsController.java             # REST endpoints (qualify, expand, assign)
├── dtos/
│   ├── AssignSupplierRequest.java       # Manual assign request body
│   ├── MatchActionResponse.java         # Ops response: leadId, leadStatus, items[]
│   └── MatchItemResult.java             # Per lead-item match outcome
├── enums/
│   ├── GeoRing.java                     # PINCODE → NATIONAL progression
│   └── MatchingStopReason.java          # Why auto-matching is parked
├── models/
│   ├── LeadItem.java                    # Match state fields (round, ring, stopped)
│   └── LeadItemMapping.java             # Per-supplier match record
├── repositories/
│   ├── LeadItemMappingRepository.java
│   ├── LeadItemRepository.java          # findMatchEligibleItems()
│   └── SupplierQuoteItemRepository.java # countResponsesByLeadItemId()
├── service/
│   ├── LeadService.java                 # Interface
│   ├── LeadServiceImpl.java             # Qualify, expand, assign, create
│   ├── LeadSupplierMatchingService.java # Core algorithm
│   ├── SupplierMatchingSchedulerService.java # 15-min SLA scheduler
│   └── matching/
│       ├── LeadItemMatchLock.java        # Concurrency guard
│       └── MatchingGeoHelper.java        # Geo, capacity, brand helpers
└── ...
src/main/resources/
├── application.properties               # app.matching.* defaults
└── matching-rules.json                  # Border states, state aliases
```
