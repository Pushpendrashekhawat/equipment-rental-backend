# Supplier Verification — Follow-up Action Items

Deferred work from admin supplier/equipment verify flows. Capture supplier-facing gaps so ops actions are clear to suppliers.

## Product rules (do not regress)

- **Portal / login access is never blocked** for `PENDING`, `NEEDS_INFO`, `VERIFIED`, or `REJECTED`.
- **Only `SUSPENDED`** may restrict login / portal access.
- Reject and Needs info change **status + eligibility**, not portal lockout.
- Today `rejectSupplier` sets `isActive=false` (matching filter). Confirm product intent: keep matching exclusion without treating `isActive` as a portal gate. Prefer `SUSPENDED` for hard blocks.

---

## Open actions

### 1. Notify supplier when admin decides
- **Status:** Open
- **Gap:** Admin verify / reject / needs-info only update DB. No email, WhatsApp, or push to the supplier.
- **Wanted:**
  - **Verified** — short confirmation (account approved / ready for leads).
  - **Needs info** — message including admin notes (what to fix/upload).
  - **Rejected** — message including reason notes (still allow portal login).
  - **Equipment reject / unverify** — message including equipment-level `verificationNotes` (e.g. unclear photos).
- **Next step:** Choose channel(s); add templates; fire from admin service methods.

### 2. Surface admin notes in supplier portal
- **Status:** Open
- **Gap:** `verificationNotes` exist on supplier (and equipment after reject-notes work) but:
  - Dashboard (`GET /api/v1/supplier/dashboard`) does **not** return `verificationNotes`.
  - Supplier portal may show status badges without the stated reason.
- **Wanted:**
  - Include `verificationStatus` + `verificationNotes` on dashboard (and equipment list/detail).
  - Portal UI: show Needs info / Rejected banners with the admin note; equipment row shows reject reason until re-verified.
- **Next step:** Extend dashboard DTO mapping + portal UI copy.

### 3. Align reject vs suspended semantics
- **Status:** Open
- **Gap:** Reject sets `isActive=false`; Needs info keeps `isActive=true`. Login does not check `supplier.isActive` today, but the flag is ambiguous.
- **Wanted:**
  - Reject → status `REJECTED` + notes; portal remains usable; excluded from matching via status (not portal lock).
  - Suspend → status `SUSPENDED` + block login/portal (only case that restricts access).
- **Next step:** Stop using `isActive=false` as a soft reject if it implies lockout; gate matching on `verificationStatus == VERIFIED` (already primary) and reserve `isActive` / user enabled for suspend only.

### 4. Equipment verify/reject supplier feedback loop
- **Status:** Partially done (admin)
- **Done:** Admin can verify/unverify equipment; reject supports optional notes; matcher can require `isVerified` via `app.matching.verified-equipment-only` (default **false**; only bites after supplier already passes verified-supplier filter).
- **Still open:** Supplier sees `isVerified` badges but may not see reject notes or get notified to re-upload.
- **Next step:** Return `verificationNotes` on supplier equipment APIs (already on DTO if mapped) + portal display + optional notify (#1).

### 5. Optional: supplier self-serve “resubmit” after Needs info / equipment reject
- **Status:** TBD
- **Idea:** After supplier uploads missing docs, auto-move `NEEDS_INFO` → `PENDING` (or notify admin queue) so ops re-reviews without a separate ticket.
- **Next step:** Product decision; then wire on document/equipment save.

### 6. Supplier profile change history (audit trail) — **important**
- **Status:** Open
- **Priority:** High — needed to maintain history of changes for a supplier profile.
- **Gap today:**
  - Only generic JPA auditing (`modifiedBy` / `modifiedDate`) on last save.
  - No history table of previous reject reasons, who flipped status earlier, or prior needs-info notes.
  - No dedicated `verifiedBy` / `verifiedAt` / action-type fields; admin UI does not show who changed what when.
- **Wanted:** Append-only audit/event log for supplier (and equipment) admin actions, e.g.:
  - Action: `VERIFY` | `REJECT` | `NEEDS_INFO` | `SUSPEND` | `EQUIPMENT_VERIFY` | `EQUIPMENT_REJECT`
  - Actor (admin user id / name)
  - Timestamp
  - Notes / reason at that time (preserve old notes when overwritten)
  - Optional before/after status snapshot
- **Next step:** Design `supplier_verification_event` (or similar) + write on each admin decision; expose timeline on admin supplier detail.

---

## Reference — what happens today (supplier POV)

| Admin action | DB / matching | Notify | Portal login | Notes visible to supplier |
|--------------|---------------|--------|--------------|---------------------------|
| Verify | `VERIFIED`, match-eligible | No | Allowed | N/A (notes cleared) |
| Needs info | `NEEDS_INFO`, not match-eligible, portal kept active | No | Allowed | Partial (not on dashboard) |
| Reject | `REJECTED`, `isActive=false`, not match-eligible | No | Allowed (not enforced) | Partial (not on dashboard) |
| Suspend | Reserved for hard block | — | **Only case that should restrict** | — |
| Equipment verify | `isVerified=true` | No | Allowed | Badge only |
| Equipment reject | `isVerified=false` + notes | No | Allowed | Notes on API/DTO; portal display TBD |

---

## Related docs

- Admin/supplier E2E gaps plan (Cursor): admin supplier gaps
- Matching notify deferred items: [`MATCHING_FOLLOWUPS.md`](./MATCHING_FOLLOWUPS.md) (#2 outbound match notifications)
