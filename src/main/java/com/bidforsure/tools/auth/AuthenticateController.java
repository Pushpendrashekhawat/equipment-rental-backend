package com.bidforsure.tools.auth;

import com.bidforsure.tools.security.JwtService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.bidforsure.tools.utils.ResponseModel;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;
import java.util.Map;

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

        return ResponseEntity.ok(LoginResponse.builder().userId(user.getUserId()).email(user.getEmail()).fullName(user.getFullName()).contactNumber(user.getPhoneNumber()).userRole(user.getRole()).token(token).build());
    }

    @PostMapping("refreshToken")
    public ResponseEntity<?> refreshTokenValue(@RequestBody Map<String,String> refreshToken) {
        String jwt = refreshToken.get("token");
        String userEmail = null;
        try {
            userEmail = this.jwtService.extractUserName(jwt);
        } catch (ExpiredJwtException  e) {
            String username = e.getClaims().getSubject();
            System.out.println(username);
            UserDetails userDetails = this.userService.loadUserByUsername(username);
            String token = this.jwtService.generateToken(userDetails);
            final User user = this.userService.userByEmail(username);

            return ResponseEntity.ok(LoginResponse.builder().userId(user.getUserId()).email(user.getEmail()).fullName(user.getFullName()).contactNumber(user.getPhoneNumber()).userRole(user.getRole()).token(token).build());

        }

        UserDetails userDetails = userService.userDetailsService().loadUserByUsername(userEmail);
        String token = this.jwtService.generateToken(userDetails);
        final User user = this.userService.userByEmail(userEmail);

        return ResponseEntity.ok(LoginResponse.builder().userId(user.getUserId()).email(user.getEmail()).fullName(user.getFullName()).contactNumber(user.getPhoneNumber()).userRole(user.getRole()).token(token).build());
    }

    @PostMapping("guestUser")
    public ResponseEntity<?> guestUser() {
        String userId = DateTimeUtils.dateToken();
        User guestUser = new User();
        guestUser.setFullName("Guest");
        guestUser.setEmail(userId+"@guest.user");
        guestUser.setPhoneNumber("9876543210");
        guestUser.setPassword(userId);
        guestUser.setRole(UserRole.GUEST);
        User savedUser = this.userService.createUser(guestUser);
        UserDetails userDetails = this.userService.loadUserByUsername(guestUser.getUsername());
        String token = this.jwtService.generateToken(userDetails);

        return ResponseEntity.ok(LoginResponse.builder()
                .userId(savedUser.getUserId())
                .email(savedUser.getEmail())
                .fullName("GuestUser")
                .contactNumber("9876543210")
                .userRole(UserRole.GUEST)
                .token(token).build());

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
