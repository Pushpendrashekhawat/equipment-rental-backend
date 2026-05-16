package com.bidforsure.tools.users.services;


import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.users.models.ProfileRequestModel;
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

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private UserRepo userRepository;

    private ModelMapper mapper;


    @Override
    public UserDetailsService userDetailsService() {
        return email -> {
            Optional<User> user = this.userRepository.getUserByPhoneNumber(email);
            if (user.isEmpty()) {
                throw new UsernameNotFoundException(AppConstant.USER_NOT_FOUND);
            }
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
        return userRepository.getUserByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException(AppConstant.USER_NOT_FOUND + phoneNumber));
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
    public ProfileRequestModel getLoggedInUserProfile(Authentication authentication){

        User user = (User) authentication.getPrincipal();

        ProfileRequestModel response = new ProfileRequestModel();

        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setGst(user.getGst());
        response.setCity(user.getCity());
        response.setState(user.getState());
        response.setAddress(user.getAddress1());

        return response;
    }

    @Override
    public ProfileRequestModel updateUserProfile(
        ProfileRequestModel profileUpdateModel,
        Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        if (profileUpdateModel.getEmail() != null &&
            !profileUpdateModel.getEmail().trim().isEmpty()) {
            String newEmail = profileUpdateModel.getEmail().trim();
            if (!newEmail.equals(user.getEmail())) {
                User existingUserByEmail = this.userByEmail(newEmail);
                if (existingUserByEmail != null &&
                    !(existingUserByEmail.getUserId() ==(user.getUserId()))) {

                    throw new RuntimeException( "Email already exists");
                }
                user.setEmail(newEmail);
            }
        }

        // FULL NAME
        if (profileUpdateModel.getFullName() != null &&
            !profileUpdateModel.getFullName().trim().isEmpty()) {

            user.setFullName(profileUpdateModel.getFullName().trim());
        }

        // GST
        if (profileUpdateModel.getGst() != null &&
            !profileUpdateModel.getGst().trim().isEmpty()) {

            String gstNumber = profileUpdateModel.getGst().trim();
            // Validate GST format
            if (!Pattern.matches(AppConstant.PHONE_REGEX, gstNumber)) {
                throw new RuntimeException("Invalid GST format. Please enter a valid GST number");
            }

            user.setGst(gstNumber);
        }

        // CITY
        if (profileUpdateModel.getCity() != null &&
            !profileUpdateModel.getCity().trim().isEmpty()) {

            user.setCity(profileUpdateModel.getCity().trim());
        }

        // STATE
        if (profileUpdateModel.getState() != null &&
            !profileUpdateModel.getState().trim().isEmpty()) {

            user.setState(profileUpdateModel.getState().trim());
        }

        // PHONE NUMBER VALIDATION + UPDATE
        if (profileUpdateModel.getPhoneNumber() != null &&
            !profileUpdateModel.getPhoneNumber().trim().isEmpty()) {

            String newPhoneNumber = profileUpdateModel.getPhoneNumber().trim();

            // Only check if user is changing number
            if (!newPhoneNumber.equals(user.getPhoneNumber( ))) {

//                User existingUserByPhone = this.getUserByPhoneNumber(newPhoneNumber);
//                // Another user already has this number
//                if (existingUserByPhone != null &&
//                    existingUserByPhone.getUserId() != user.getUserId()) {
//                    throw new RuntimeException("Phone number already exists");
//                }
//                user.setPhoneNumber(newPhoneNumber);
                throw new RuntimeException(
                    "Mobile number cannot be updated. Please contact support if you need to change it."
                );
            }
        }

        User savedUser = userRepository.save(user);

        ProfileRequestModel response = new ProfileRequestModel();

        response.setEmail(savedUser.getEmail());
        response.setFullName(savedUser.getFullName());
//        response.setPhoneNumber(savedUser.getPhoneNumber());
        response.setGst(savedUser.getGst());
        response.setCity(savedUser.getCity());
        response.setState(savedUser.getState());
        response.setAddress(savedUser.getAddress1());

        return response;
    }

    @Override
    public void updateUser(User user) {
        this.userRepository.save(user);
    }

}
