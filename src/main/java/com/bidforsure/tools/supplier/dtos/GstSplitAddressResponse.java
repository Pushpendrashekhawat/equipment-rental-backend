package com.bidforsure.tools.supplier.dtos;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class GstSplitAddressResponse {
    private String buildingName;
    private String street;
    private String location;
    private String buildingNumber;
    private String district;
    private String state;
    private String city;
    private String flatNumber;
    private String latitude;
    private String longitude;
    private String pincode;
}
