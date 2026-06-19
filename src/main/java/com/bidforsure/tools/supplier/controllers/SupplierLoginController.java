package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.auth.request.VerifyOtpRequest;
import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.supplier.dtos.SupplierResponseDTO;
import com.bidforsure.tools.supplier.services.SupplierService;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier")
@Validated
@AllArgsConstructor
@Slf4j
public class SupplierLoginController {
    private final SupplierService supplierService;
    private final UserService userService;

    @PostMapping("/login/send/otp")
    public ResponseEntity<?> sendLoginOtp(@RequestParam @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number") String mobileNumber) throws BadRequestException {
        try {
            userService.createOrUpdateUserWithOtp(mobileNumber, UserRole.SUPPLIER);
            return ResponseModel.success("OTP sent successfully to " + mobileNumber);
        } catch(BadRequestException ex) {
            throw ex;
        } catch(Exception e) {
            log.error("Error sending OTP to {}: {}", mobileNumber, e.getMessage());
            return ResponseModel.error("Failed to send OTP. Please try again.");
        }
    }

    @PostMapping("/login/validate/otp")
    public ResponseEntity<?> validateLoginOtp(@RequestBody VerifyOtpRequest request) {
        try {
            SupplierResponseDTO supplierResponseDTO = supplierService.validateOtpAndCreateOrUpdateSupplier(request);
            return ResponseModel.success("OTP verified successfully.", supplierResponseDTO);
        } catch (Exception e) {
            log.error("Failed to validate OTP {}: for mobile {} :: {}", request.getOtp(), request.getPhoneNumber(), e.getMessage());
            return ResponseModel.error("Invalid OTP. Please try again.");
        }
    }
}
