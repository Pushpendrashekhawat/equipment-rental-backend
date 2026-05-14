package com.bidforsure.tools.users.services;

import com.bidforsure.tools.users.models.ProfileRequestModel;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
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

    ProfileRequestModel getLoggedInUserProfile(Authentication authentication);

    ProfileRequestModel updateUserProfile(ProfileRequestModel profileUpdateModel, Authentication authentication);

    void updateUser(User user);
}
