package com.bidforsure.tools.users.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "USERS")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;
    //    @NotBlank(message = "User Name should not be null")
//    @NotNull(message = "User Name should not be null")
//    @NotEmpty(message = "User Name should not be null")
    @Column(unique = false, nullable = false)
    @Size(max = 50)
    @Email(message = "invalid email")
    private String email;
    @Column(nullable = false)
    @NotBlank(message = "Full Name should not be empty")
    @NotNull(message = "Full Name should not be empty")
    @NotEmpty(message = "Full Name should not be empty")
    @Size(max = 20, min = 2, message = "Name should be contain minimum 3 and maximum 20 digits")
    private String fullName;
    @Column(nullable = false, unique = true)
//    @NotBlank(message = "Phone Number should not be empty")
//    @NotNull(message = "Phone Number should not be empty")
//    @NotEmpty(message = "Phone Number should not be empty")
    @Size(max = 11, min = 10, message = "Phone Number should be contain 10 digits")
    private String phoneNumber;
    @NotBlank(message = "Password should not be null")
    @NotNull(message = "Password should not be null")
    @NotEmpty(message = "Password should not be null")
    private String password;
    private UserRole role;
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = "Invalid GST number")
    private String gst;
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Invalid PAN number")
    private String panCard;
    private String jobSiteAddress;
    private String address1;
    private String address2;
    private String city;
    private String state;
    private String pinCode;

    //    Otp
    private String otp;
    //    Otp Expiry Time
    private LocalDateTime otpExpiry;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return email;
    }

}
