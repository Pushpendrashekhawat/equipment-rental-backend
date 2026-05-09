package com.bidforsure.tools.users.services;


import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.bidforsure.tools.utils.OtpUtils;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private UserRepo userRepository;

    private ModelMapper mapper;

    @Override
    public UserDetailsService userDetailsService() {
        return phoneNumber -> {
            Optional<User> user = this.userRepository.findByPhoneNumber(phoneNumber);
            if (user.isEmpty()) {
                throw new UsernameNotFoundException("User not found");
            }
            return this.mapper.map(user.get(), new TypeToken<UserDetails>() {
            }.getType());
        };
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user = this.userRepository.findByPhoneNumber(username);
        if (username.isEmpty()) {
            throw new UsernameNotFoundException("no user found!");
        }
        return user.get();
    }

    @Override
    public User userByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }

    @Override
    public User createUser(User newUser) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        return this.userRepository.save(newUser);

}
    @Override
    public User getUserByPhoneNumber(String phoneNumber) {
        return userRepository.getUserByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("User not found with phone number: " + phoneNumber));
    }

    @Override
    public Page<User> getAllUsers(Integer start, Integer size) {
        Pageable pageable = PageRequest.of(start, size);
        return this.userRepository.findAll(pageable);
    }

    @Override
    public Page<User> getAllUsersByRole(UserRole role, Integer start, Integer size) {
        Pageable pageable = PageRequest.of(start, size);
        return this.userRepository.findAllByRole(role, pageable);
    }

    @Override
    public void updateUser(User user) {
        this.userRepository.save(user);
    }

    @Override
    public User createOrUpdateUserWithOtp(final String mobile, UserRole role) {
//        final String otp = OtpUtils.generateOtp(4);
        final String otp = "1234"; // test otp will replace later with above line
        final LocalDateTime expiry = OtpUtils.getOtpExpiry(10);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        User user = userRepository.getUserByPhoneNumber(mobile)
            .orElseGet(() -> {
                String userId = DateTimeUtils.dateToken();
                User newUser = new User();
                newUser.setFullName("Guest");
                newUser.setEmail(mobile + "@guest.user");
                newUser.setPhoneNumber(mobile);
                newUser.setPassword(passwordEncoder.encode(userId));
                newUser.setRole(role);
                return newUser;
            });
        user.setOtp(otp);
        user.setOtpExpiry(expiry);
        userRepository.save(user);
        return user;
    }

    @Override
    public boolean isvalidOtp(User user, String otp) {
        if (user.getOtp() == null || user.getOtpExpiry() == null || !otp.equals(user.getOtp()) || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return false;
        }
        return true;
    }

}
