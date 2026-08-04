# Supplier Matching — Follow-up Action Items

Track deferred work from the matching rewrite review. Address these after the core matcher is stable.

## Open actions

### 1. Supplier lead API access bypass (security)
- **Status:** Deferred
- **Issue:** `GET /api/v1/lead/all` and `GET /api/v1/lead/items/{id}` can return leads/jobsite details to any supplier without a `LeadItemMapping`.
- **Intent:** Matching should control visibility; suppliers should only see mapped leads.
- **Next step:** Enforce mapping-scoped access on supplier list/detail endpoints (or redact address fields for unmapped leads).

### 2. Outbound match notifications (WhatsApp + Email)
- **Status:** Next implementation candidate (confirm requirements first)
- **Audience to confirm:** suppliers on new match, and/or ops/admin on match/expand?
- **Channels requested:** WhatsApp + email
- **Current state:** Mappings set `notifiedAt` as visibility timestamp only — no send happens. Matcher must not depend on notification success.
- **Blockers / needs:**
  - WhatsApp: today only OTP template integration exists; need approved Meta template(s) for lead-match body params, template name in config, recipient phone (supplier user).
  - Email: `EmailService` + Thymeleaf already work; need template + recipient list (supplier email and/or `app.mail.adminMail` / sales).
- **Decide:** notify once per supplier per lead item vs every new mapping; set `notifiedAt` only after successful delivery?

### 3. Exact model preference field model
- **Status:** Remind later
- **Issue:** `preferredModelBrand` stores combined strings (e.g. `"Hyundai 210"`); fragile vs true brand/model fields.
- **Next step:** Prefer `masterEquipmentId` equality + explicit `preferredBrand` / `preferredModel` fields.

### 4. Manual assign ↔ automated match sync
- **Status:** Partially done
- **Done:** Ops assign no longer advances `matchRound` / `lastMatchedAt` (`matchRound=null` on ops mapping).
- **Open:** Product rules for how ops-assigned suppliers interact with SLA expand, batch caps, and quote-stop.

### 5. Quote counting semantics
- **Status:** TBD
- **Issue:** Stop condition counts quote rows (`QUOTED`/`ACCEPTED`), not distinct suppliers.
- **Decide:** `COUNT(*)` vs `COUNT(DISTINCT supplier_id)`; whether ops-recorded quotes count.

### 6. Candidate loading / memory
- **Status:** TBD (explain done; optimize later)
- **Issue:** One query per master equipment loads all matching supplier rows into memory before taking top 10.
- **Next step:** Batch by product / page per geo ring until batch is full.

### 7. Multi-instance duplicate mapping safety
- **Status:** Partial
- **Done:** In-JVM `LeadItemMatchLock` per lead item.
- **Open:** Add DB `UNIQUE(lead_item_id, supplier_equipment_id)` (and/or distributed lock) for multi-replica deploys.

### 8. Qualify / expand eligibility polish
- **Status:** Optional
- Consider restricting auto-match to `QUALIFIED` only (drop `UNDER_NEGOTIATION` / auto-qualify on expand) if ops wants a stricter gate.

---

## Done in matching rewrite (reference)

- Geo ring nearest-first matcher with batch cap
- Qualify-gated matching; SLA expand scheduler; ops expand/assign APIs
- Round-based qty + brand relax (default round 2)
- Speculative density/capacity JSON removed — Product min/max only
- Empty rounds do not set `lastMatchedAt` (no false 2h wait)
- Qualify idempotent once `matchRound > 0`
- Quote submit → `QUOTED` + `onSupplierQuoteSubmitted` stop signal
- Match exceptions rethrown (transaction rollback)
