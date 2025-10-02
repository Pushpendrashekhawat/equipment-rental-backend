package com.bidforsure.tools.users.models;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationModel {

    @NotBlank(message = "Email should not be null")
    @NotNull(message = "Email should not be null")
    @NotEmpty(message = "Email should not be null")
    @Email(message = "Email is not valid")
    private String email;

    @NotBlank(message = "phone no should not be null")
    @NotNull(message = "phone no should not be null")
    @NotEmpty(message = "phone no should not be null")
    @Size(min = 10, max = 16, message = "Phone Number should be contains 10-16 digits")
    private String phoneNumber;

    @NotBlank(message = "Name should not be empty")
    @NotEmpty(message = "Name should not be empty")
    @NotNull(message = "Name should not be empty")
    @Size(max = 20, min = 2, message = "Name should be contain minimum 3 and maximum 20 digits")
    private String fullName;

    @NotBlank(message = "Password should not be null")
    @NotNull(message = "Password should not be null")
    @NotEmpty(message = "Password should not be null")
    private String password;

}


