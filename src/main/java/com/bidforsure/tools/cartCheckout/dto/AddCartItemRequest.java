package com.bidforsure.tools.cartCheckout.dto;

import com.bidforsure.tools.lead.enums.TenureUnit;
import jakarta.validation.constraints.Min;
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
public class AddCartItemRequest {

    @NotNull(message = "Product ID is required")
    @Min(value = 1, message = "Product ID must be greater than 0")
    private Long productId;
    private String startDate;
    private String endDate;
    private Integer quantity;
    private Integer tenureValue;
    private TenureUnit tenureUnit;
    private String location;
}
