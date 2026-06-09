package com.bidforsure.tools.auth.request;

import com.bidforsure.tools.constant.AppConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GuestUserRequest {
    @NotBlank(message = AppConstant.PHONE_NUMBER_REQUIRED)
    @Pattern(regexp = AppConstant.PHONE_REGEX, message = AppConstant.INVALID_PHONE_NUMBER)
    private String phoneNumber;
}
