package com.bidforsure.tools.lead.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeadItemRequest {
    /** Present on admin update to target an existing lead item. */
    private Long leadItemId;
    @NotNull
    private Long productId;
    /** Optional free-text brand preference (e.g. Hyundai). */
    private String preferredBrand;
    /** Optional free-text model preference (e.g. 210). */
    private String preferredModel;
    /**
     * Optional manufacturing-year preference: {@code 2020}, {@code 2020+}, or {@code 2018-2022}.
     * Ranking only — does not hard-exclude suppliers.
     */
    private String preferredYear;
    /**
     * Optional exact capacity demand (scenario: fixed tonnage).
     * When null, matcher uses Product min/max band.
     */
    private Double exactCapacity;
    /** Unit for {@link #exactCapacity}; when null, Product.capacityUnit is used. */
    private String exactCapacityUnit;
    @NotNull
    @Min(1)
    private Integer quantity;
    private String rentalStartDate;
    private String rentalEndDate;
    /** Contract length when end date is not provided (e.g. 6 with MONTHS). */
    private Integer tenureValue;
    /** DAYS, MONTHS, or YEARS. */
    private String tenureUnit;
    private Double estimatedUnitRate;
    private Double estimatedTotalRate;
}
