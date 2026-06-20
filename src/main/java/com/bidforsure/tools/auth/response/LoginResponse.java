package com.bidforsure.tools.auth.response;

import com.bidforsure.tools.users.models.UserRole;
import lombok.*;

import java.util.Set;

@Builder
public record LoginResponse(
         long userId,
         String email,
         String contactNumber,
         String fullName,
         Set<UserRole> userRole,
         String token
) {}
