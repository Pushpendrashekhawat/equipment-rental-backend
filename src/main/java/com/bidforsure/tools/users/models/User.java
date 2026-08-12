package com.bidforsure.tools.users.models;

import com.bidforsure.tools.constant.AppConstant;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    @Column(nullable = true)
    @Size(max = 50)
    @Email(message = "invalid email")
    private String email;
    @Column(nullable = true)
    private String fullName;
    @Column(nullable = false, unique = true)
    @Size(max = 11, min = 10, message = "Phone Number should be contain 10 digits")
    private String phoneNumber;
    @Column(nullable = true)
    private String password;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<UserRole> roles = new HashSet<>();
    @Pattern( regexp = "^\\d{2}[A-Z]{5}\\d{4}[A-Z][1-9A-Z]Z[\\dA-Z]$", message = AppConstant.TAX_ID_GST_INVALID)
    private String gst;
    private String businessName;
    @Pattern(regexp = "^[A-Z]{5}\\d{4}[A-Z]$", message = AppConstant.TAX_ID_PAN_INVALID)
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
        return roles.stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.name())).toList();
    }

    @Override
    public String getUsername() {
        return phoneNumber;
    }

}
