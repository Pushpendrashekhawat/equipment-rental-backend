package com.bidforsure.tools.products.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductModelsResponse {
    private Long id;
    private String modelNumber;
    private String brandName;
}
