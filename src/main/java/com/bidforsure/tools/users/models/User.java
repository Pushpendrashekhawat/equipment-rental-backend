package com.bidforsure.tools.users.models;

import com.bidforsure.tools.constant.AppConstant;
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
    @Column(unique = false, nullable = true)
    @Size(max = 50)
    @Email(message = "invalid email")
    private String email;
    private String fullName;
    @Column(nullable = false, unique = true)
    @Size(max = 11, min = 10, message = "Phone Number should be contain 10 digits")
    private String phoneNumber;
    @NotBlank(message = "Password should not be null")
    @NotNull(message = "Password should not be null")
    @NotEmpty(message = "Password should not be null")
    private String password;
    @Enumerated(EnumType.STRING)
    private UserRole role;
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = AppConstant.TAX_ID_GST_INVALID)
    private String gst;
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = AppConstant.TAX_ID_PAN_INVALID)
    private String panCard;
    private String jobSiteAddress;
    private String address1;
    private String address2;
    private String city;
    private String state;
    private String pinCode;
    private String otp;
    private LocalDateTime otpExpiry;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return phoneNumber;
    }

}
