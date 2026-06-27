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
public class PrincipalAddress {
    @JsonProperty("adr")
    private String fullAddress;
    @JsonProperty("addr")
    private AddressDetail addr;
}
