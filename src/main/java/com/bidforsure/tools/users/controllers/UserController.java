package com.bidforsure.tools.users.controllers;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.users.models.ProfileRequestModel;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRegistrationModel;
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
        log.info(AppConstant.CREATE_ADMIN );
        User user = this.userService.userByEmail(userRegistrationModel.getEmail()); // find the existing user with
        if (user != null) {
            return ResponseModel.error(AppConstant.ADMIN_ALREADY_EXIST);
        } else {
            User newUser = new User();
            newUser.setEmail(userRegistrationModel.getEmail());
            newUser.setPhoneNumber(userRegistrationModel.getPhoneNumber());
            newUser.setFullName(userRegistrationModel.getFullName());
            newUser.setPassword(userRegistrationModel.getPassword());
            newUser.setRole(UserRole.ADMIN);
            this.userService.createUser(newUser);
            log.info("CreateAdmin with {}", userRegistrationModel.getEmail());
            return ResponseModel.created(AppConstant.ADMIN_CREATED_SUCCESS);
        }
    }

    @GetMapping("profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        ProfileRequestModel response = this.userService.getLoggedInUserProfile(authentication);
        return ResponseModel.success(AppConstant.USER_FETCH_SUCCESS, response);
    }

    @PutMapping("profile")
    public ResponseEntity<?> updateProfile(@RequestBody @Valid ProfileRequestModel userRequestModel,
                                           Authentication authentication) {
        log.info("Update profile request for user");
        try {
            ProfileRequestModel updatedProfile = this.userService.updateUserProfile(userRequestModel,authentication);
            log.info("Profile update request received | userId={} | email={} | requestPayload={}",
                authentication.getName(),
                userRequestModel.getEmail(),
                userRequestModel
            );
            return ResponseModel.success(AppConstant.PROFILE_UPDATED_SUCCESS , updatedProfile);
        } catch (RuntimeException e) {
            log.error("Profile update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        } catch (Exception e) {
            log.error("Profile update failed | userId={} | email={} | error={}",
                authentication.getName(),
                userRequestModel.getEmail(),
                e.getMessage(),
                e
            );
            return ResponseModel.error(AppConstant.PROFILE_UPDATE_FAILED );
        }
    }

}
