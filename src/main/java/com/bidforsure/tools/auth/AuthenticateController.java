package com.bidforsure.tools.auth;

import com.bidforsure.tools.security.JwtService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@AllArgsConstructor
public class AuthenticateController {
    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private UserService userService;
    /**
     * Generate token and user details
     *
     * @param loginRequest - userName and password
     * @return userDetails with token
     */
    @PostMapping("login")
    public ResponseEntity<?> generateTokenValue(@RequestBody @Valid LoginRequest loginRequest) {
        ResponseEntity<?> auth = authenticateUser(loginRequest.getUserName(), loginRequest.getPassword());
        if (auth != null) return auth;
        UserDetails userDetails = this.userService.loadUserByUsername(loginRequest.getUserName());
        String token = this.jwtService.generateToken(userDetails);
        final User user = this.userService.userByEmail(loginRequest.getUserName());

        return ResponseEntity.ok(LoginResponse.builder().email(user.getEmail()).fullName(user.getFullName()).contactNumber(user.getPhoneNumber()).userRole(user.getRole()).token(token).build());
    }

    private ResponseEntity<?> authenticateUser(String userName, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));
        } catch (UsernameNotFoundException e) {
            return ResponseModel.error("User not found");
        } catch (LockedException e) {
            return ResponseModel.error("Your Account has been locked, Please connect with administrator");
        } catch (AccountExpiredException e) {
            return ResponseModel.error("Your Account has been suspended, Please connect with administrator");
        } catch (CredentialsExpiredException e) {
            return ResponseModel.error("Your Credentials has been expired, Please connect with administrator");
        } catch (DisabledException e) {
            return ResponseModel.error("Your Account has been disabled, Please connect with administrator");
        } catch (BadCredentialsException e) {
            return ResponseModel.error("Invalid Credentials");
        }
        return null;
    }
}
