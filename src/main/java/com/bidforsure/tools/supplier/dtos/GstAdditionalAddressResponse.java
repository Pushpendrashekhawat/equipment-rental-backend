package com.bidforsure.tools.supplier.dtos;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class GstAdditionalAddressResponse {
    private String address;
    private GstSplitAddressResponse splitAddress;
}
