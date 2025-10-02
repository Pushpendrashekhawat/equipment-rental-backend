package com.bidforsure.tools.auth;

import com.bidforsure.tools.users.models.UserRole;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String email;
    private long userId;
    private String contactNumber;
    private String fullName;
    private String token;
    private UserRole userRole;
}
