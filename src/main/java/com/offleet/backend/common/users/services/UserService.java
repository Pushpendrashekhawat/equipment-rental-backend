package com.offleet.backend.common.users.services;

import com.offleet.backend.common.users.models.User;
import com.offleet.backend.common.users.models.UserRole;
import org.springframework.data.domain.Page;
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

    void updateUser(User user);
}
