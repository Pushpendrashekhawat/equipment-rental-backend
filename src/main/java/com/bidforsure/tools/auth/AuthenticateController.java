package com.bidforsure.tools.auth;

import com.bidforsure.tools.auth.request.GuestUserRequest;
import com.bidforsure.tools.auth.request.LoginRequest;
import com.bidforsure.tools.auth.request.VerifyIOtpRequest;
import com.bidforsure.tools.auth.response.GuestResponse;
import com.bidforsure.tools.auth.response.LoginResponse;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.security.JwtService;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.smsGateway.MsgService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.bidforsure.tools.utils.ResponseModel;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;


@RestController
@CrossOrigin

public class AuthenticateController {


    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private UserService userService;
    private UserRepo userRepo;
    private MsgService msgService;

    public AuthenticateController(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService, UserRepo userRepo, MsgService msgService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.userRepo = userRepo;
        this.msgService = msgService;
    }


    /**
     * Generate token and user details
     *
     * @param loginRequest - userName and password
     * @return userDetails with token
     */
    @PostMapping("admin-login")
    public ResponseEntity<?> generateTokenValue(@RequestBody @Valid LoginRequest loginRequest) {
        ResponseEntity<?> auth = authenticateUser(loginRequest.getUserName(), loginRequest.getPassword());
        if (auth != null) return auth;
        UserDetails userDetails = this.userService.loadUserByUsername(loginRequest.getUserName());
        String token = this.jwtService.generateToken(userDetails);
        final User user = this.userService.userByEmail(loginRequest.getUserName());

        return ResponseEntity.ok(LoginResponse.builder().userId(user.getUserId()).email(user.getEmail()).fullName(user.getFullName()).contactNumber(user.getPhoneNumber()).userRole(user.getRole()).token(token).build());
    }

    @PostMapping("refreshToken")
    public ResponseEntity<?> refreshTokenValue(@RequestBody Map<String, String> refreshToken) {
        String jwt = refreshToken.get("token");
        String userEmail = null;
        try {
            userEmail = this.jwtService.extractUserName(jwt);
        } catch (ExpiredJwtException e) {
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


    @PostMapping("login")
    public ResponseEntity<?> userLogin(@RequestBody GuestUserRequest request) {

        String phoneNumber = request.getPhoneNumber();

        // 1️⃣ Validate phone number
        if (phoneNumber == null || !phoneNumber.matches("\\d{10}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid phone number");
        }

        // 2️⃣ Generate OTP & expiry
        String otp = String.valueOf((int) (Math.random() * 9000) + 1000);
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(10);

        // 3️⃣ Find user
        Optional<User> optionalUser = userRepo.getUserByPhoneNumber(phoneNumber);
        User user;

        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            user.setOtp(otp);
            user.setOtpExpiry(expiry);
        } else {
            String userId = DateTimeUtils.dateToken();
            user = new User();
            user.setFullName("Guest");
            user.setEmail(userId + "@guest.user");
            user.setPhoneNumber(phoneNumber);
            user.setPassword(userId);
            user.setRole(UserRole.RENTER);
            user.setOtp(otp);
            user.setOtpExpiry(expiry);
        }

        // 4️⃣ Save user
        userRepo.save(user);

        // 5️⃣ Send OTP
//        String smsError = String.valueOf(msgService.sendOtp(phoneNumber, otp, AppConstant.TEMPLATE_ID));

        return ResponseEntity.ok(new GuestResponse(phoneNumber, otp, AppConstant.OTP_SENT_SUCCESS));
        // ✅ Success response
    }

    // in progress
    @PostMapping("verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyIOtpRequest request) {

        String phoneNumber = request.getPhoneNumber();
        String otp = request.getOtp();

        // 1️⃣ Fetch user from DB by phone number
        User guestUser = userRepo.getUserByPhoneNumber(phoneNumber).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.USER_NOT_FOUND));

        // 2️⃣ Check OTP & expiry
        if (guestUser.getOtp() == null || !guestUser.getOtp().equals(otp) || guestUser.getOtpExpiry() == null || guestUser.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.INVALID_OR_EXPIRED_OTP);
        }

        // 3️⃣ OTP verified ✅, generate JWT
        UserDetails userDetails = userService.loadUserByUsername(guestUser.getUsername());
        String token = jwtService.generateToken(userDetails);

        // 4️⃣ Clear OTP fields after successful verification
        guestUser.setOtp(null);
        guestUser.setOtpExpiry(null);
        userService.createUser(guestUser); // save updated user
        return ResponseEntity.ok(new LoginResponse(guestUser.getUserId(), guestUser.getEmail(), guestUser.getFullName(), guestUser.getPhoneNumber(), guestUser.getRole(), token));

    }

    @PostMapping("resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody GuestUserRequest request) {

        String phoneNumber = request.getPhoneNumber();

        // 1️⃣ Fetch user by phone number
        User user = userRepo.getUserByPhoneNumber(phoneNumber).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.USER_NOT_FOUND));

        // 2️⃣ Generate new OTP
        String otp = String.valueOf((int) (Math.random() * 9000) + 1000);

        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        // 3️⃣ Save updated OTP
        userRepo.save(user);

        // 4️⃣ (Optional) Send OTP via SMS gateway
//        msgService.sendOtp(phoneNumber, otp, AppConstant.TEMPLATE_ID);

        // 5️⃣ Return response (OTP only for dev)
        return ResponseEntity.ok(new GuestResponse(user.getPhoneNumber(), otp, AppConstant.OTP_GENERATED_SUCCESS));
    }


    private ResponseEntity<?> authenticateUser(String userName, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));
        } catch (UsernameNotFoundException e) {
            return ResponseModel.error(AppConstant.USER_NOT_FOUND);
        } catch (LockedException e) {
            return ResponseModel.error(AppConstant.ACCOUNT_LOCKED);
        } catch (AccountExpiredException e) {
            return ResponseModel.error(AppConstant.ACCOUNT_EXPIRED);
        } catch (CredentialsExpiredException e) {
            return ResponseModel.error(AppConstant.CREDENTIALS_EXPIRED);
        } catch (DisabledException e) {
            return ResponseModel.error(AppConstant.ACCOUNT_DISABLED);
        } catch (BadCredentialsException e) {
            return ResponseModel.error(AppConstant.INVALID_CREDENTIALS);
        }
        return null;
    }
}
