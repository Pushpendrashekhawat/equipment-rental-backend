# Lead Field Mapping — CRM, Admin Create, Matching & Figma

Ops reference for creating leads that **match correctly** and **display properly** on supplier All Leads / My Leads / detail.

Admin create (`POST /api/v1/lead/admin/create`) already auto-`QUALIFIED` and runs matching. CRM-imported `NEW` leads do not appear in **My Leads** until they are qualified and a `LeadItemMapping` exists.

---

## CRM → Offleet field mapping

| CRM field | Offleet field | Notes |
|-----------|---------------|--------|
| Equipment (free text) | `items[].productId` | **Must** map to an Offleet catalog Product (capacity band). Do not store free text as the demand key. |
| Exact capacity (optional) | `items[].exactCapacity` + `exactCapacityUnit` | **Fixed** demand only. **Range:** leave null → matcher uses Product min/max. |
| Preferred Brand | `items[].preferredBrand` | Round-1 matching preference |
| Model Name | `items[].preferredModel` | Round-1 matching preference |
| Min Model Year | `items[].preferredYear` | Use `2020`, `2020+`, or `2018-2022` (ranking only) |
| Quantity | `items[].quantity` | Required |
| Expected Start (+ Work Tenure) | `items[].rentalStartDate` + `rentalEndDate` | Always store **explicit end date** (derive from tenure if CRM only has start + tenure) |
| Rate Type / Expected Rate | `rentalUnit` + `rentalCharge` | DAY / WEEK / MONTH / HOUR |
| Shift Type / Shift Hours | `shiftType` + `shiftHrs` | Shown on supplier detail |
| Food / Accommodation scopes | `foodIncluded` / `accommodationIncluded` | Map Yes → true |
| Zip / Postal Code | `jobsiteAddress.pincode` | **Required** for nearest-first geo matching |
| City / State / Street | `jobsiteAddress.city` / `state` / `addressLine` | Required with pincode |
| Payment Due Days | `paymentTermDays` | Numeric days |
| Advance checkbox / months | `isAdvanceIncluded` / `advanceRentMonths` | Optional |
| Lead Title / Description / Remarks / Source / Contact | `leadTitle` / `leadDescription` / `remarks` / `leadSource` / name / mobile / email | Contact required for renter user |

### CRM fields not used by matching (safe to ignore for v1)

Lead Owner, CRM Lead Status, Lead Incoming Date, Website, Spare Parts Lead, Salutation, Mobilisation/Demobilisation checkboxes, free-text Payment Terms paragraph (prefer `paymentTermDays`), lat/long.

---

## Capacity demand (range vs fixed)

| Scenario | Admin UI | API fields | Matcher |
|----------|----------|------------|---------|
| **Range** (e.g. any 20–25 ton) | Capacity demand → Product range | `exactCapacity` omitted | Product `minCapacity`/`maxCapacity` |
| **Fixed** (e.g. exactly 20 ton) | Capacity demand → Fixed + value + unit | `exactCapacity` = 20, `exactCapacityUnit` = TON | Exact value (unit defaults to Product if omitted) |

Listing/detail `minCapacity`/`maxCapacity` expose the **effective** demand (exact value when set, else Product band). Detail also returns raw `exactCapacity` / `exactCapacityUnit` when set.

---

## Figma supplier UI ↔ Offleet data

### All Leads / My Leads card

| Figma | Source | Rule |
|-------|--------|------|
| Equipment title | `productName` | From selected Product |
| Capacity band (e.g. 30-40 Ton or 20 Ton) | `minCapacity`–`maxCapacity` + `capacityUnit` | **Effective** demand (override or Product) |
| Location | `city`, `state` | Jobsite |
| Contract period | `jobStartDate`–`jobEndDate` | From rental start/end; tenure label = derived |
| ID / Posted ago | `leadItemId` / `createdAgo` | Auto |

### Lead detail

| Figma | Source | Rule |
|-------|--------|------|
| Quantity, shift, inclusions, rate, payment days | Lead / LeadItem detail DTO | Fill on admin create |
| Preferred brand / model / year | `preferredBrand` / `preferredModel` / `preferredYear` | Optional but recommended |
| Scope tags (fuel, operator, food, accom) | Boolean flags on Lead | Align CRM scopes → booleans |
| Quote deadline, urgency remarks, lead distance, terrain, load type, principal company, site nickname, free-text payment paragraph, mob/demob | **Not in schema v1** | Defer — do not block matching |

### Recommended Figma adjustments (keep UI honest to Offleet)

- Show **effective** capacity (fixed shows as single value when min == max).
- Model year as preference (`2020+`), not a hard filter badge.
- Tenure = start–end dates (or days computed), not a separate CRM-only unit.
- Demote or hide until backend exists: quote deadline, lead distance, terrain, load type, principal company.

---

## Admin create checklist (P0)

Required for match + list/detail quality:

1. Product (category → subcategory → product)
2. Capacity mode: **range** (default) or **fixed** (exact value within product band)
3. Quantity ≥ 1
4. Rental start **and** end dates (end ≥ start)
5. Jobsite address line, city, state, **6-digit pincode**
6. Contact first/last name + 10-digit mobile
7. Rental charge + unit

Recommended:

- Preferred brand / model / year
- Shift type + shift hours
- Payment due days, advance included + advance rent months
- Inclusion checkboxes
- Project name / type / lead source

---

## Visibility reminder

| Surface | Condition |
|---------|-----------|
| All Leads | Lead item exists and is listable |
| My Leads | Supplier has a `LeadItemMapping` (admin create triggers match; CRM sync must qualify) |
| Detail | Same APIs; My Leads detail also exposes project name/type/contract |

See also: [`SUPPLIER_MATCHING_ALGORITHM.md`](./SUPPLIER_MATCHING_ALGORITHM.md).
