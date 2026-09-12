# Supplier Matching — Follow-up Action Items

Track deferred work from the matching rewrite review. Address these after the core matcher is stable.

## Open actions

### 1. Supplier lead API access bypass (security)
- **Status:** Deferred
- **Issue:** `GET /api/v1/lead/all` and `GET /api/v1/lead/items/{id}` can return leads/jobsite details to any supplier without a `LeadItemMapping`.
- **Intent:** Matching should control visibility; suppliers should only see mapped leads.
- **Next step:** Enforce mapping-scoped access on supplier list/detail endpoints (or redact address fields for unmapped leads).

### 2. Outbound match notifications (WhatsApp + Email)
- **Status:** Partially started
- **Done:** Admin email on supplier quote submit → `MAIL_ADMIN_EMAIL` / `app.mail.adminMail`, template `admin-supplier-quote-notification`.
- **Still open:** Supplier (or admin) notify on **match** via WhatsApp + email; admin deep-link to supplier page.
- **WhatsApp blockers:** OTP-only Meta template today; need approved lead/match template + recipient rules.

### 3. Exact model preference field model
- **Status:** Done
- **Done:** Item-level `preferredBrand` / `preferredModel` / `preferredYear` on create request + `LeadItem`
  (separate columns; replaces old combined `preferred_model_brand`).
  - `masterEquipmentId` removed from create request; backend may still set `LeadItem.masterEquipment`
    when brand+model uniquely resolve under the product.
  - Preferences are stored exactly as sent (not back-filled from master).
  - Matcher: master ID or brand/model strings gate round 1; year is ranking-only.
- **Open:** Wire checkout/admin UI to collect preference fields.

### 4. Manual assign ↔ automated match sync
- **Status:** Partially done
- **Done:** Ops assign no longer advances `matchRound` / `lastMatchedAt` (`matchRound=null` on ops mapping).
- **Open:** Product rules for how ops-assigned suppliers interact with SLA expand, batch caps, and quote-stop.

### 5. Quote counting semantics
- **Status:** Done (product: do not park on received quotes)
- **Done:** Auto-match parks only on **accept** (`QUOTE_ACCEPTED`). Submitted-quote volume and `min-quotes-required` do not stop expand.
- **Open:** If a received-quote cap is needed later, define count semantics (`COUNT(*)` vs distinct supplier) then — not as a matching stop today.

### 6. Candidate loading / memory
- **Status:** TBD (explain done; optimize later)
- **Issue:** One query per master equipment loads all matching supplier rows into memory before taking top 10.
- **Next step:** Batch by product / page per geo ring until batch is full.

### 7. Multi-instance duplicate mapping safety
- **Status:** Partial
- **Done:** In-JVM `LeadItemMatchLock` per lead item.
- **Open:** Add DB `UNIQUE(lead_item_id, supplier_equipment_id)` (and/or distributed lock) for multi-replica deploys.

### 8. Qualify / expand eligibility polish
- **Status:** Partially done
- **Done:** Expand no longer auto-qualifies `NEW` — throws if lead is not QUALIFIED / UNDER_NEGOTIATION.
- **Open (optional):** Restrict auto-match to `QUALIFIED` only (drop `UNDER_NEGOTIATION`) if ops wants a stricter gate.

---

## Done in matching rewrite (reference)

- Geo ring nearest-first matcher with batch cap
- Qualify-gated matching; SLA expand scheduler; ops expand/assign APIs
- Round-based qty + brand relax (default round 2)
- Speculative density/capacity JSON removed — Product min/max only
- Empty rounds do not set `lastMatchedAt` (no false 2h wait)
- Qualify idempotent once `matchRound > 0`
- Quote submit → item `QUOTED` only (does not park). Quote accept → `QUOTE_ACCEPTED` park
- Match exceptions rethrown (transaction rollback)
