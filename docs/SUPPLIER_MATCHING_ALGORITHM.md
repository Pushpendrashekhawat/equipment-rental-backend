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

#### Round 3+ — keep expanding

Subsequent rounds continue searching for new (not previously matched) suppliers. The same relaxation rules apply. The search keeps going until:

- At least **1 supplier quote** is received (configurable), or
- Ops manually stops the search, or
- The lead is cancelled / fulfilled / accepted

### What suppliers see

Matched suppliers see the lead in their portal (`/supplier/all`). They can view lead details and submit a quote. The first quote stops further automatic expansion (ops can still force-expand if needed).

### Ops controls

| Action | API | What it does |
|---|---|---|
| Qualify a lead | `POST /{leadId}/qualify` | Marks lead QUALIFIED and runs initial matching |
| Force expand | `POST /items/{leadItemId}/expand-match` | Immediately expands the search (doesn't wait for 2h timeout) |
| Manual assign | `POST /items/{leadItemId}/assign-supplier` | Assigns a specific supplier to the lead (can be unverified) |

### Ranking within each round

When multiple suppliers qualify, they're ordered by preference:

1. **Closer geography first** — same pincode beats same city, which beats same state, etc.
2. **Exact model match first** — if the lead specified a brand/model, exact matches rank above alternatives
3. **Full quantity first** — suppliers with enough units rank above partial-quantity suppliers
4. **Capacity closeness** — equipment closer to the **effective** demand mid-point (lead-item override, else Product band) scores higher
5. **Currently available** — suppliers who marked equipment as available get a small boost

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
      LeadSupplierMatchingService.runMatch(leadItemId, forceExpand)
             │
             ├─ Gate checks (status, deleted, quotes)
             ├─ Determine round rules (qty hard/soft, brand strict/relaxed)
             ├─ findAndRankCandidates() ─── MatchingGeoHelper
             │    ├─ Product → MasterEquipment list
             │    ├─ Capacity filter (LeadItem.exactCapacity if set, else Product min/max)
             │    ├─ Brand preference filter (round 1 only)
             │    ├─ DB query per master → SupplierEquipment (verified, qty, availability)
             │    ├─ Classify each into GeoRing (PINCODE → NATIONAL)
             │    └─ Score and rank
             ├─ selectBatch() — take top 10 unused, within current max ring
             ├─ Expand rings in-run if batch < 10
             └─ Persist LeadItemMapping rows + update LeadItem state
```

### Key classes

| Class | Purpose |
|---|---|
| `LeadSupplierMatchingService` | Core algorithm: `runMatch()`, `findAndRankCandidates()`, `selectBatch()` |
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
| `app.matching.min-quotes-required` | `1` | Quotes needed to stop auto-expand |
| `app.matching.response-timeout-hours` | `2` | Hours before auto-expand |
| `app.matching.verified-suppliers-only` | `true` | Only verified suppliers in auto-match |
| `app.matching.require-live-availability` | `false` | Treat availability as soft (stale data) |
| `app.matching.relax-quantity-from-round` | `2` | Round at which partial qty is allowed |
| `app.matching.relax-brand-from-round` | `2` | Round at which exact model opens to capacity range |
| `app.matching.rules-resource` | `classpath:matching-rules.json` | Border states and aliases |

### Data model

**LeadItem** (match state fields):

| Field | Purpose |
|---|---|
| `matchRound` | Current round number (0 = never matched) |
| `currentGeoRing` | Farthest ring reached so far |
| `lastMatchedAt` | When the last successful batch was created (drives 2h SLA) |
| `brandPreferenceRelaxed` | Whether exact model has been opened to capacity range |
| `matchingStopped` | True when enough quotes received or ops closed matching |
| `preferredBrand` | Optional renter brand preference |
| `preferredModel` | Optional renter model preference |
| `preferredYear` | Optional year preference (`2020` / `2020+` / `2018-2022`) — ranking only |
| `masterEquipment` | Optional linked catalog model (explicit id or unique brand+model resolve) |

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

### Ranking formula

```
rankScore = (NATIONAL.ordinal - ring.ordinal) * 100   // geo dominance
           + exactModelBoost (50 if preferred brand/model / linked master matches)
           + yearBoost (30 if preferredYear matches manufacturingYear)
           + capacityClosenessScore (0-20, closer to product mid = higher)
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
| Auto (SLA) | Scheduler every 15 min checks `lastMatchedAt + responseTimeoutHours < now` |
| Ops manual | `POST /items/{leadItemId}/expand-match` calls `runMatch(id, forceExpand=true)` |
| No-result pass-through | If a round finds 0 suppliers, `lastMatchedAt` is NOT updated — scheduler retries sooner |

### What changes per round

| Dimension | Round 1 | Round 2+ |
|---|---|---|
| Brand/model | Exact only (if preferredBrand/Model or linked master set) | Full product capacity range; exact still ranked first |
| Year | Ranking only (never hard-excludes) | Ranking only |
| Quantity | Hard: `qty >= lead qty` | Soft: partial allowed; full ranked first |
| Geography | Expands within the run to fill batch | Continues from where the last round stopped |
| Already matched | N/A | Excluded (deduped by equipment ID) |

### Concurrency

- `LeadItemMatchLock` prevents concurrent `runMatch` calls for the same lead item (in-memory `ConcurrentHashMap`).
- Runtime exceptions are re-thrown so `@Transactional` rolls back.
- Scheduler uses a 20-minute safety timeout to prevent overlap with the next 15-minute tick.

### Quote-stop lifecycle

1. Supplier submits a quote → `SupplierQuoteItem` with `bidStatus = QUOTED` is persisted
2. `LeadService.onSupplierQuoteSubmitted(leadItemId)` should be called from the quote submission path
3. This checks quote count against `minQuotesRequired`; if met, sets `matchingStopped = true`
4. Scheduler and auto-expand skip stopped items
5. Ops can still force-expand via API (overrides `matchingStopped`)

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
│   └── MatchActionResponse.java         # Response for ops actions
├── enums/
│   └── GeoRing.java                     # PINCODE → NATIONAL progression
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
