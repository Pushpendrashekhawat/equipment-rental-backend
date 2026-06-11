package com.bidforsure.tools.users.services;

import com.bidforsure.tools.users.models.ProfileDto;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
public interface UserService {

    UserDetailsService userDetailsService();

    User userByEmail(String email);

    UserDetails loadUserByUsername(String username);

    User createUser(User newUser);

    User getUserByPhoneNumber(String phoneNumber);

    Page<User> getAllUsers(Integer start, Integer size);

    Page<User> getAllUsersByRole(UserRole role, Integer start, Integer size);

    ProfileDto getLoggedInUserProfile(Authentication authentication);

    ProfileDto updateUserProfile(ProfileDto profileDto, Authentication authentication);

    User createOrUpdateUserWithOtp(String phoneNumber, UserRole role);

    void updateUser(User user);

    boolean isvalidOtp(User user, @NotBlank(message = "OTP is required") String otp);

    /** Find or create a renter for phone OTP login (phone + role only; profile fields optional). */
    User findOrCreateOtpUser(String phoneNumber);

    /** Throws {@link IllegalArgumentException} if email belongs to a different user. */
    void ensureEmailAvailableForUser(String email, long userId);
}
