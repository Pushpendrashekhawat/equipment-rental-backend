package com.bidforsure.tools.supplier.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class GstinVerifyRequest {
    @NotBlank
    @JsonProperty("GSTIN")
    private String gstin;

    @Size(max = 200)
    @JsonProperty("business_name")
    private String businessName;
}
