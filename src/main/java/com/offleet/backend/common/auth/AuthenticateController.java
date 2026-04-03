package com.offleet.backend.common.auth;

import com.offleet.backend.common.auth.request.GuestUserRequest;
import com.offleet.backend.common.auth.request.LoginRequest;
import com.offleet.backend.common.auth.request.VerifyOtpRequest;
import com.offleet.backend.common.auth.response.GuestResponse;
import com.offleet.backend.common.auth.response.LoginResponse;
import com.offleet.backend.common.constant.AppConstant;
import com.offleet.backend.common.security.JwtService;
import com.offleet.backend.common.smsGateway.MsgService;
import com.offleet.backend.common.users.models.User;
import com.offleet.backend.common.users.models.UserRole;
import com.offleet.backend.common.users.repositories.UserRepo;
import com.offleet.backend.common.users.services.UserService;
import com.offleet.backend.common.utils.DateTimeUtils;
import com.offleet.backend.common.utils.OtpUtils;
import com.offleet.backend.common.utils.ResponseModel;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private PasswordEncoder passwordEncoder;

    public AuthenticateController(AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtService jwtService, UserService userService, UserRepo userRepo, MsgService msgService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
        this.userRepo = userRepo;
        this.msgService = msgService;
        this.passwordEncoder = passwordEncoder;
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

        if (phoneNumber == null || !phoneNumber.matches("\\d{10}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid phone number");
        }


        String otp = OtpUtils.generateOtp(4);
        LocalDateTime expiry = OtpUtils.getOtpExpiry(10);
        Optional<User> optionalUser = userRepo.getUserByPhoneNumber(phoneNumber);
        User user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            user.setOtp(otp);
            user.setOtpExpiry(expiry);
        } else {
            String userId = DateTimeUtils.dateToken();
            user = new User();
            user.setFullName("guest");
            user.setEmail(phoneNumber + "@guest.user");
            user.setPhoneNumber(phoneNumber);
            user.setPassword(passwordEncoder.encode(String.valueOf(userId)));
            user.setRole(UserRole.RENTER);
            user.setOtp(otp);
            user.setOtpExpiry(expiry);
        }
        userRepo.save(user);

        // TODO: Send OTP via SMS/WhatsApp once integration is ready
//        msgService.sendOtp(phoneNumber, otp, AppConstant.TEMPLATE_ID);

        return ResponseEntity.ok(new GuestResponse(phoneNumber,otp, AppConstant.OTP_SENT_SUCCESS));
    }

    // in progress
    @PostMapping("verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {

        String phoneNumber = request.getPhoneNumber();
        String otp = request.getOtp();

        // 1️⃣ Fetch unique user
        User guestUser = userRepo.getUserByPhoneNumber(phoneNumber).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.USER_NOT_FOUND));

        // 2️⃣ Validate OTP
        if (guestUser.getOtp() == null || !guestUser.getOtp().equals(otp) || guestUser.getOtpExpiry() == null || guestUser.getOtpExpiry().isBefore(LocalDateTime.now())) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.INVALID_OR_EXPIRED_OTP);
        }

        // 3️⃣ Generate JWT
        UserDetails userDetails = userService.getUserByPhoneNumber(phoneNumber);
        String token = jwtService.generateToken(userDetails);
        // 4️⃣ Clear OTP
        guestUser.setOtp(null);
        guestUser.setOtpExpiry(null);
        userRepo.save(guestUser);
        return ResponseEntity.ok(new LoginResponse(guestUser.getUserId(), guestUser.getEmail(), guestUser.getFullName(), guestUser.getPhoneNumber(), guestUser.getRole(), token));
    }

    @PostMapping("resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody GuestUserRequest request) {

        String phoneNumber = request.getPhoneNumber();

        // 1️⃣ Fetch user by phone number
        User user = userRepo.getUserByPhoneNumber(phoneNumber).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, AppConstant.USER_NOT_FOUND));
        user.setOtp(null);
        user.setOtpExpiry(null);
        // 2️⃣ Generate new OTP
        String otp = OtpUtils.generateOtp(4);

        user.setOtp(otp);
        user.setOtpExpiry(OtpUtils.getOtpExpiry(10));

        // 3️⃣ Save updated OTP
        userRepo.save(user);

        // TODO: Send OTP via SMS/WhatsApp once integration is ready
//        msgService.sendOtp(phoneNumber, otp, AppConstant.TEMPLATE_ID);

        return ResponseEntity.ok(new GuestResponse(user.getPhoneNumber(),otp, AppConstant.OTP_GENERATED_SUCCESS));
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
