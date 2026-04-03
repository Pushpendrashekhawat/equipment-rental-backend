package com.offleet.backend.common.users.controllers;

import com.offleet.backend.common.users.models.User;
import com.offleet.backend.common.users.models.UserRegistrationModel;
import com.offleet.backend.common.users.models.UserRole;
import com.offleet.backend.common.users.services.UserService;
import com.offleet.backend.common.utils.DateTimeUtils;
import com.offleet.backend.common.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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

}
