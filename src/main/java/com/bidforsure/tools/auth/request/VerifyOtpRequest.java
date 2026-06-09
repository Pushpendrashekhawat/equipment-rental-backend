package com.bidforsure.tools.auth.request;

import com.bidforsure.tools.constant.AppConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOtpRequest {

    @NotBlank(message = AppConstant.PHONE_NUMBER_REQUIRED)
    @Pattern(regexp = AppConstant.PHONE_REGEX, message = AppConstant.INVALID_PHONE_NUMBER)
    private String phoneNumber;

    @NotBlank(message = "OTP is required")
    @Pattern(regexp = "^\\d{4}$", message = "Invalid OTP")
    private String otp;

}
