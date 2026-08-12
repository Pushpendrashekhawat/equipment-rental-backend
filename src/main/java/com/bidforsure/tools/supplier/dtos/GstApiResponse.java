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
public class GstApiResponse {
    @JsonProperty("flag")
    private Boolean flag;
    @JsonProperty("message")
    private String message;
    @JsonProperty("data")
    private GstData data;
}
