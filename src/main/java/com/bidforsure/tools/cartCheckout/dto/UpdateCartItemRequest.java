package com.bidforsure.tools.cartCheckout.dto;

import com.bidforsure.tools.lead.enums.TenureUnit;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCartItemRequest {
    private String startDate;
    private String endDate;
    private Integer quantity;
    private Integer tenureValue;
    private TenureUnit tenureUnit;
    private String location;
}

