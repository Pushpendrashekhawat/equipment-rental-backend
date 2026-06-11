package com.bidforsure.tools.users.services;


import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.users.models.ProfileDto;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private UserRepo userRepository;

    private ModelMapper mapper;


    @Override
    public UserDetailsService userDetailsService() {
        return phoneNumber -> {
            User user = this.userRepository.getUserByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new UsernameNotFoundException(AppConstant.USER_NOT_FOUND));
            return this.mapper.map(user, new TypeToken<UserDetails>() {
            }.getType());
        };
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.userRepository.findByEmail(username);
        if (user == null) {
            throw new UsernameNotFoundException(AppConstant.USER_NOT_FOUND);
        }
        return user;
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
        return userRepository.getUserByPhoneNumber(phoneNumber).orElseThrow(() -> new RuntimeException(AppConstant.USER_NOT_FOUND + ": " + phoneNumber));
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
    public ProfileDto getLoggedInUserProfile(Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        ProfileDto response = new ProfileDto();
        response.setEmail(nullIfBlank(user.getEmail()));
        response.setFullName(nullIfBlank(user.getFullName()));
        response.setPhoneNumber(user.getPhoneNumber());
        response.setGst(user.getGst());
        response.setCity(user.getCity());
        response.setState(user.getState());
        response.setAddress(user.getAddress1());
        response.setBusinessName(user.getBusinessName());

        return response;
    }

    @Override
    public ProfileDto updateUserProfile(ProfileDto profileDto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        if (profileDto.getFullName() != null) user.setFullName(profileDto.getFullName());
        if (profileDto.getGst() != null) user.setGst(profileDto.getGst());
        if (profileDto.getCity() != null) user.setCity(profileDto.getCity());
        if (profileDto.getState() != null) user.setState(profileDto.getState());
        if (profileDto.getAddress() != null) user.setAddress1(profileDto.getAddress());
        if (profileDto.getBusinessName() != null) user.setBusinessName(profileDto.getBusinessName());
        if (profileDto.getEmail() != null) {
            String email = profileDto.getEmail().isBlank() ? null : profileDto.getEmail().trim();
            if (email != null) {
                ensureEmailAvailableForUser(email, user.getUserId());
            }
            user.setEmail(email);
        }
        User savedUser = userRepository.save(user);
        ProfileDto response = new ProfileDto();
        response.setEmail(nullIfBlank(savedUser.getEmail()));
        response.setFullName(nullIfBlank(savedUser.getFullName()));
        response.setPhoneNumber(savedUser.getPhoneNumber());
        response.setGst(savedUser.getGst());
        response.setCity(savedUser.getCity());
        response.setState(savedUser.getState());
        response.setAddress(savedUser.getAddress1());
        response.setBusinessName(savedUser.getBusinessName());
        return response;
    }

    @Override
    public void updateUser(User user) {
        this.userRepository.save(user);
    }

    @Override
    public void ensureEmailAvailableForUser(String email, long userId) {
        if (email == null || email.isBlank()) {
            return;
        }
        User existing = userRepository.findByEmail(email.trim());
        if (existing != null && existing.getUserId() != userId) {
            throw new IllegalArgumentException(AppConstant.EMAIL_ALREADY_IN_USE);
        }
    }

    @Override
    public User findOrCreateOtpUser(String phoneNumber) {
        return userRepository.getUserByPhoneNumber(phoneNumber)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setPhoneNumber(phoneNumber);
                newUser.setRole(UserRole.RENTER);
                return newUser;
            });
    }

    private static String nullIfBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

}
