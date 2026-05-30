package com.bidforsure.tools.lead.dtos;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeadItemRequest {
    @NotNull
    private Long productId;
    private Long masterEquipmentId;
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
