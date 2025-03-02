package com.bidforsure.tools.users.models;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;

    @NotBlank(message = "User Name should not be null")
    @NotNull(message = "User Name should not be null")
    @NotEmpty(message = "User Name should not be null")
    @Column(unique = true, nullable = false)
    @Size(max = 50)
    @Email(message = "invalid email")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Full Name should not be empty")
    @NotNull(message = "Full Name should not be empty")
    @NotEmpty(message = "Full Name should not be empty")
    @Size(max = 20, min = 2, message = "Name should be contain minimum 3 and maximum 20 digits")
    private String fullName;

    @Column(nullable = false)
    @NotBlank(message = "Phone Number should not be empty")
    @NotNull(message = "Phone Number should not be empty")
    @NotEmpty(message = "Phone Number should not be empty")
    @Size(max = 11, min = 10, message = "Phone Number should be contain 10 digits")
    private String phoneNumber;

    @NotBlank(message = "Password should not be null")
    @NotNull(message = "Password should not be null")
    @NotEmpty(message = "Password should not be null")
    private String password;

    private UserRole role;
}
