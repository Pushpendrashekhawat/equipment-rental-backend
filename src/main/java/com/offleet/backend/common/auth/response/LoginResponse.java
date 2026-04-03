package com.offleet.backend.common.auth.response;

import com.offleet.backend.common.users.models.UserRole;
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
