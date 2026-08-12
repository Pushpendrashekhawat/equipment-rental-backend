package com.bidforsure.tools.supplier.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GstData {
    @JsonProperty("lgnm")
    private String legalName;
    @JsonProperty("tradeNam")
    private String tradeName;
    @JsonProperty("ctb")
    private String constitutionOfBusiness;
    @JsonProperty("sts")
    private String status;
    @JsonProperty("gstin")
    private String gstin;
    @JsonProperty("pradr")
    private PrincipalAddress principalAddress;
}
