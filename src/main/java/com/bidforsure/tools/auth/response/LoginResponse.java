package com.bidforsure.tools.auth.response;

import com.bidforsure.tools.users.models.UserRole;
import lombok.*;

@Builder
public record LoginResponse(
         long userId,
         String email,
         String contactNumber,
         String fullName,
         UserRole userRole,
         String token
) {}
