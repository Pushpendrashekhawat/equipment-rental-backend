package com.bidforsure.tools.enquiry.models;
import com.bidforsure.tools.constant.AppConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProductEnquiryRequest {

    @NotNull(message = AppConstant.PRODUCT_ID_REQUIRED)
    private Long productId;
    @NotBlank(message = AppConstant.FIRST_NAME_REQUIRED)
    private String fullName;
    @Pattern(regexp = AppConstant.PHONE_REGEX, message = AppConstant.INVALID_PHONE_NUMBER)
    private String phoneNumber;
    private String email;

    @NotBlank(message = AppConstant.CITY_REQUIRED)
    private String city;
    private String rentalPeriod;
}
