package com.bidforsure.tools.supplier.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Data
public class GstinVerifyResponse {
    @JsonProperty("reference_id")
    private Long referenceId;

    @JsonProperty("GSTIN")
    private String gstin;

    @JsonProperty("legal_name_of_business")
    private String legalNameOfBusiness;

    @JsonProperty("trade_name_of_business")
    private String tradeNameOfBusiness;

    @JsonProperty("center_jurisdiction")
    private String centerJurisdiction;

    @JsonProperty("state_jurisdiction")
    private String stateJurisdiction;

    @JsonProperty("date_of_registration")
    private String dateOfRegistration;

    @JsonProperty("constitution_of_business")
    private String constitutionOfBusiness;

    @JsonProperty("taxpayer_type")
    private String taxpayerType;

    @JsonProperty("gst_in_status")
    private String gstInStatus;

    @JsonProperty("last_update_date")
    private String lastUpdateDate;

    @JsonProperty("nature_of_business_activities")
    private List<String> natureOfBusinessActivities;

    @JsonProperty("principal_place_address")
    private String principalPlaceAddress;

    @JsonProperty("principal_place_split_address")
    private GstSplitAddressResponse principalPlaceSplitAddress;

    @JsonProperty("additional_address_array")
    private List<GstAdditionalAddressResponse> additionalAddressArray;

    private Boolean valid;

    private String message;
}
