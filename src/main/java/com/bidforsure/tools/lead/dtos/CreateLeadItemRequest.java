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
    @NotNull
    @Min(1)
    private Integer quantity;
    @NotNull
    private String rentalStartDate;
    @NotNull
    private String rentalEndDate;
    private Double estimatedUnitRate;
    private Double estimatedTotalRate;
}
