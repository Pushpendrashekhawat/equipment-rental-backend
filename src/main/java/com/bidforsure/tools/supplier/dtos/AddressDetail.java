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
public class AddressDetail {
    @JsonProperty("bnm")
    private String buildingName;
    @JsonProperty("st")
    private String street;
    @JsonProperty("loc")
    private String locality;
    @JsonProperty("dst")
    private String district;
    @JsonProperty("stcd")
    private String state;
    @JsonProperty("pncd")
    private String pincode;
    @JsonProperty("city")
    private String city;
}
