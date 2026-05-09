package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.auth.request.VerifyOtpRequest;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.security.JwtService;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.users.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final UserRepo userRepo;
    private final UserService userService;
    private final JwtService jwtService;
    private final SubcategoryRepo subcategoryRepo;

    @Override
    @Transactional
    public SupplierResponseDTO validateOtpAndCreateOrUpdateSupplier(VerifyOtpRequest request) {
        User user = userRepo.findByPhoneNumber(request.getPhoneNumber())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No User Found with phone number: " + request.getPhoneNumber()
            ));
        if(!userService.isvalidOtp(user, request.getOtp())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid OTP provided for phone number: " + request.getPhoneNumber()
            );
        }
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepo.save(user);
        Supplier supplier = supplierRepository.findByUser(user).orElseGet(() -> createSupplier(user));
        SupplierResponseDTO supplierResponseDTO = mapSupplierToResponseDTO(supplier);
        supplierResponseDTO.setToken(jwtService.generateToken(user));
        return supplierResponseDTO;
    }

    private Supplier createSupplier(User user) {
        Supplier supplier = new Supplier();
        supplier.setUser(user);
        supplier.setCurrentStep(RegistrationStep.GST_VERIFICATION);
        supplier.setProfileCompletionPercentage(10);
        supplier.setVerificationStatus(VerificationStatus.PENDING);
        supplier.setCreatedDate(LocalDateTime.now());
        supplier.setModifiedDate(LocalDateTime.now());
        return supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO verifyAndSaveGST(long supplierId, String gstNumber) {
        log.info("Verifying GST for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (!RegistrationStep.GST_VERIFICATION.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        // Check if GST already exists
        if (supplierRepository.findByGstNumber(gstNumber).isPresent()) {
            throw new RuntimeException("GST number already registered");
        }

        supplier.setGstNumber(gstNumber);
        supplier.setGstVerified(true);
        supplier.setCurrentStep(RegistrationStep.CATEGORY_SELECTION);
        supplier.setProfileCompletionPercentage(20);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("GST verified for supplier: {}", supplierId);
        return mapSupplierToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO selectEquipmentCategories(long supplierId, List<Long> subcategoryIds) {
        log.info("Selecting equipment categories for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (!RegistrationStep.CATEGORY_SELECTION.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        List<Subcategory> subcategories = subcategoryRepo.findSubCategoryBySubcategoryIds(subcategoryIds);
        supplier.setCurrentStep(RegistrationStep.REGISTERED);
        supplier.setProfileCompletionPercentage(40);
        supplier.setModifiedDate(LocalDateTime.now());
        supplier.setSubcategories(subcategories);
        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Equipment categories selected for supplier: {}", supplierId);
        return mapSupplierToResponseDTO(savedSupplier);
    }

    @Override
    public SupplierResponseDTO getSupplierById(long supplierId) {
        log.info("Fetching supplier with ID: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        return mapSupplierToResponseDTO(supplier);
    }

    @Override
    public List<SupplierResponseDTO> getAllSuppliers() {
        log.info("Fetching all suppliers");
        return supplierRepository.findAll()
            .stream()
            .map(this::mapSupplierToResponseDTO)
            .toList();
    }

    @Override
    @Transactional
    public SupplierResponseDTO updateSupplier(long supplierId, SupplierRegistrationRequestDTO requestDTO) {
        log.info("Updating supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setBusinessName(requestDTO.getBusinessName());
        supplier.setPanNumber(requestDTO.getPanNumber());
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier updatedSupplier = supplierRepository.save(supplier);
        log.info("Supplier updated: {}", supplierId);
        return mapSupplierToResponseDTO(updatedSupplier);
    }

    @Override
    @Transactional
    public void deleteSupplier(long supplierId) {
        log.info("Deleting supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setIsDeleted(true);
        supplierRepository.save(supplier);
        log.info("Supplier deleted (soft): {}", supplierId);
    }

    @Override
    @Transactional
    public Supplier verifySupplier(long supplierId) {
        log.info("Verifying supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setVerificationStatus(VerificationStatus.VERIFIED);
        supplier.setModifiedDate(LocalDateTime.now());

        return supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public Supplier rejectSupplier(long supplierId, String notes) {
        log.info("Rejecting supplier: {} with notes: {}", supplierId, notes);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setVerificationStatus(VerificationStatus.REJECTED);
        supplier.setVerificationNotes(notes);
        supplier.setIsActive(false);
        supplier.setModifiedDate(LocalDateTime.now());

        return supplierRepository.save(supplier);
    }

    @Override
    public SupplierOnboardingStepDTO getOnboardingProgress(long supplierId) {
        log.info("Getting onboarding progress for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        SupplierOnboardingStepDTO dto = new SupplierOnboardingStepDTO();
        dto.setSupplierId(supplier.getSupplierId());
        dto.setCurrentStep(supplier.getCurrentStep().toString());
        dto.setProfileCompletionPercentage(supplier.getProfileCompletionPercentage());
        dto.setPhoneNumber(supplier.getUser().getPhoneNumber());
        dto.setBusinessName(supplier.getBusinessName());
        dto.setGstNumber(supplier.getGstNumber());
        dto.setGstVerified(supplier.getGstVerified());
        if (supplier.getRegisteredAddress() != null) {
            dto.setRegisteredAddress(supplier.getRegisteredAddress().getAddressLine());
        }

        return dto;
    }

    private SupplierResponseDTO mapSupplierToResponseDTO(Supplier supplier) {
        return SupplierResponseDTO.builder()
            .supplierId(supplier.getSupplierId())
            .businessName("test Business")
            .businessType(supplier.getBusinessType())
            .gstNumber(supplier.getGstNumber())
            .gstVerified(supplier.getGstVerified())
            .isRegistered(RegistrationStep.REGISTERED.equals(supplier.getCurrentStep()) ? true : false)
            .panNumber(supplier.getPanNumber())
            .registeredAddress("Shop No. 12, Ground Floor Sai Complex, MG Road Near Sikandarpur Metro Station Gurgaon, Haryana - 122002")
            .verificationStatus(supplier.getVerificationStatus())
            .profileCompletionPercentage(supplier.getProfileCompletionPercentage())
            .isActive(supplier.getIsActive())
            .currentStep(RegistrationStep.REGISTERED.equals(supplier.getCurrentStep()) ? null : supplier.getCurrentStep())
            .phoneNumber(supplier.getUser().getPhoneNumber())
            .email(supplier.getUser().getEmail())
            .fullName(supplier.getUser().getFullName())
            .build();
    }

    @Override
    public SupplierResponseDTO getSupplierDetails(User user) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        return mapCompleteSupplierToResponseDTO(supplier);
    }

    private SupplierResponseDTO mapCompleteSupplierToResponseDTO(Supplier supplier) {
        SupplierResponseDTO supplierResponseDTO = mapSupplierToResponseDTO(supplier);
        SupplierBankDetailsResponseDTO bankDetailsDTO = null;
        SupplierBankDetails bankDetails = supplier.getBankDetails();
        if (bankDetails != null) {
            bankDetailsDTO = SupplierBankDetailsResponseDTO.builder()
                .bankDetailsId(bankDetails.getBankDetailId())
                .accountHolderName(bankDetails.getAccountHolderName())
                .accountNumber(bankDetails.getAccountNumber())
                .ifscCode(bankDetails.getIfscCode())
                .bankName(bankDetails.getBankName())
                .branchName(bankDetails.getBranchName())
                .accountType(bankDetails.getAccountType().name())
                .build();
        }
        supplierResponseDTO.setSupplierBankDetailsDTO(bankDetailsDTO);
        return supplierResponseDTO;

    }
}

