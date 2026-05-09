package com.bidforsure.tools.users.controllers;

import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRegistrationModel;
import com.bidforsure.tools.users.models.UserRequestModel;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("user")
@AllArgsConstructor
@Slf4j
public class UserController {
    private UserService userService;

    // ------------------Admin--------------------------------------
    @PostMapping("admin")
    public ResponseEntity<?> createAdmin(@RequestBody @Valid UserRegistrationModel userRegistrationModel) {
        log.info("CreateAdmin");
        User user = this.userService.userByEmail(userRegistrationModel.getEmail()); // find the existing user with
        if (user != null) {
            return ResponseModel.error("Admin already exist with this user");
        } else {
            User newUser = new User();
            newUser.setEmail(userRegistrationModel.getEmail());
            newUser.setPhoneNumber(userRegistrationModel.getPhoneNumber());
            newUser.setFullName(userRegistrationModel.getFullName());
            newUser.setPassword(userRegistrationModel.getPassword());
            newUser.setRole(UserRole.ADMIN);
            this.userService.createUser(newUser);
            log.info("CreateAdmin with {}",userRegistrationModel.getEmail());
            return ResponseModel.created("Admin created successfully");
        }
    }

    @GetMapping("profile")
    public ResponseEntity<?> getProfile(Authentication authentication){
        UserRequestModel userRequestModel = this.userService.getLoggedInUserProfile(authentication);
        return ResponseModel.success("user Fetch successfully",userRequestModel);
    }

    @PutMapping("update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody @Valid UserRequestModel userRequestModel,
                                          Authentication authentication) {
        log.info("Update profile request for user");
        try {
            UserRequestModel updatedProfile = this.userService.updateUserProfile(userRequestModel, authentication);
            log.info("Profile updated successfully for user");
            return ResponseModel.success("Profile updated successfully", updatedProfile);
        } catch (RuntimeException e) {
            log.error("Profile update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to update profile", e);
            return ResponseModel.error("Failed to update profile");
        }
    }

}
