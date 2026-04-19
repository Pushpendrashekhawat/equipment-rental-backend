package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.users.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    @Transactional
    public SupplierResponseDTO initiateMobileRegistration(String phoneNumber) {
        log.info("Initiating mobile registration for phone: {}", phoneNumber);

        // Check if user with phone already exists
        Optional<User> existingUser = userRepo.findByPhoneNumber(phoneNumber);
        if (existingUser.isPresent()) {
            throw new RuntimeException("Phone number already registered");
        }

        // Create new user
        User user = new User();
        user.setPhoneNumber(phoneNumber);
        user.setRole(UserRole.SUPPLIER);
        user.setFullName("John Doe");
        user.setPassword(UUID.randomUUID().toString().replace("-", ""));
        User savedUser = this.userService.createUser(user);

        // Create supplier
        Supplier supplier = new Supplier();
        supplier.setUser(savedUser);
        supplier.setCurrentStep(RegistrationStep.MOBILE_VERIFICATION);
        supplier.setProfileCompletionPercentage(10);
        supplier.setVerificationStatus(VerificationStatus.PENDING);
        supplier.setCreatedDate(LocalDateTime.now());
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Mobile registration initiated for supplier: {}", savedSupplier.getSupplierId());
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO verifyAndSaveGST(long supplierId, String gstNumber) {
        log.info("Verifying GST for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (!RegistrationStep.MOBILE_VERIFICATION.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        // Check if GST already exists
        if (supplierRepository.findByGstNumber(gstNumber).isPresent()) {
            throw new RuntimeException("GST number already registered");
        }

        supplier.setGstNumber(gstNumber);
        supplier.setGstVerified(true);
        supplier.setCurrentStep(RegistrationStep.GST_VERIFICATION);
        supplier.setProfileCompletionPercentage(20);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("GST verified for supplier: {}", supplierId);
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO saveBusinessDetails(long supplierId, SupplierRegistrationRequestDTO requestDTO) {
        log.info("Saving business details for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        if (!RegistrationStep.GST_VERIFICATION.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        // Create registered address
        Address registeredAddress = new Address();
        registeredAddress.setAddressLine(requestDTO.getAddressLine1());
        registeredAddress.setCity(requestDTO.getCity());
        registeredAddress.setState(requestDTO.getState());
        registeredAddress.setPincode(requestDTO.getPincode());
        registeredAddress.setAddressType(AddressType.REGISTERED);

        supplier.setBusinessName(requestDTO.getBusinessName());
        supplier.setBusinessType(BusinessType.INDIVIDUAL); // Can be changed in future
        supplier.setRegisteredAddress(registeredAddress);
        supplier.setPanNumber(requestDTO.getPanNumber());

        // Update user details
        User user = supplier.getUser();
        user.setFullName(requestDTO.getFullName());
        user.setAddress1(requestDTO.getAddressLine1());
        user.setCity(requestDTO.getCity());
        user.setState(requestDTO.getState());
        user.setPinCode(requestDTO.getPincode());
        userRepo.save(user);

        supplier.setCurrentStep(RegistrationStep.BUSINESS_DETAILS);
        supplier.setProfileCompletionPercentage(35);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Business details saved for supplier: {}", supplierId);
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO selectEquipmentCategories(long supplierId, List<Long> subcategoryIds) {
        log.info("Selecting equipment categories for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (!RegistrationStep.BUSINESS_DETAILS.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        // Category selection logic can be extended
        supplier.setCurrentStep(RegistrationStep.CATEGORY_SELECTION);
        supplier.setProfileCompletionPercentage(50);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Equipment categories selected for supplier: {}", supplierId);
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO saveBankDetails(long supplierId, SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Saving bank details for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setCurrentStep(RegistrationStep.BANK_DETAILS);
        supplier.setProfileCompletionPercentage(85);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Bank details saved for supplier: {}", supplierId);
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO addEquipment(long supplierId, SupplierEquipmentDTO equipmentDTO) {
        log.info("Adding equipment for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setCurrentStep(RegistrationStep.EQUIPMENT_ADDITION);
        supplier.setProfileCompletionPercentage(100);
        supplier.setVerificationStatus(VerificationStatus.PENDING);
        supplier.setModifiedDate(LocalDateTime.now());

        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Equipment added for supplier: {}", supplierId);
        return mapToResponseDTO(savedSupplier);
    }

    @Override
    public SupplierResponseDTO getSupplierById(long supplierId) {
        log.info("Fetching supplier with ID: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        return mapToResponseDTO(supplier);
    }

    @Override
    public List<SupplierResponseDTO> getAllSuppliers() {
        log.info("Fetching all suppliers");
        return supplierRepository.findAll()
            .stream()
            .map(this::mapToResponseDTO)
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
        return mapToResponseDTO(updatedSupplier);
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

    @Override
    public Optional<Supplier> findByGstNumber(String gstNumber) {
        return supplierRepository.findByGstNumber(gstNumber);
    }

    @Override
    public Optional<Supplier> findByPanNumber(String panNumber) {
        return supplierRepository.findByPanNumber(panNumber);
    }

    @Override
    public Optional<Supplier> findByUserId(long userId) {
        return userRepo.findById(userId)
            .flatMap(supplierRepository::findByUser);
    }

    private SupplierResponseDTO mapToResponseDTO(Supplier supplier) {
        return SupplierResponseDTO.builder()
            .supplierId(supplier.getSupplierId())
            .businessName(supplier.getBusinessName())
            .businessType(supplier.getBusinessType())
            .gstNumber(supplier.getGstNumber())
            .gstVerified(supplier.getGstVerified())
            .panNumber(supplier.getPanNumber())
            .registeredAddress(supplier.getRegisteredAddress() != null ? supplier.getRegisteredAddress().getAddressLine() : "")
            .verificationStatus(supplier.getVerificationStatus())
            .profileCompletionPercentage(supplier.getProfileCompletionPercentage())
            .isActive(supplier.getIsActive())
            .currentStep(supplier.getCurrentStep())
            .createdDate(supplier.getCreatedDate())
            .modifiedDate(supplier.getModifiedDate())
            .phoneNumber(supplier.getUser().getPhoneNumber())
            .email(supplier.getUser().getEmail())
            .fullName(supplier.getUser().getFullName())
            .build();
    }

    @Override
    public SupplierResponseDTO getSupplierByPhoneNumber(String phoneNumber) {
        log.info("Fetching supplier with phone number: {}", phoneNumber);

        Optional<Supplier> supplier = userRepo.findByPhoneNumber(phoneNumber)
            .flatMap(user -> supplierRepository.findByUser(user));

        if (supplier.isEmpty()) {
            throw new RuntimeException("Supplier not found with phone number: " + phoneNumber);
        }

        return mapToResponseDTO(supplier.get());
    }
}

