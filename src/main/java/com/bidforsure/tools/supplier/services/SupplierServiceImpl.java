package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.auth.request.VerifyOtpRequest;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.security.JwtService;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.settings.models.AppConfig;
import com.bidforsure.tools.settings.repositories.AppConfigRepo;
import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.mapper.SupplierDataMapper;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentImagesRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.users.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ResponseStatusException;
import com.bidforsure.tools.supplier.dtos.GstApiResponse;
import com.bidforsure.tools.supplier.dtos.GstData;
import com.bidforsure.tools.supplier.dtos.AddressDetail;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final UserRepo userRepo;
    private final UserService userService;
    private final JwtService jwtService;
    private final SubcategoryRepo subcategoryRepo;
    private final GstVerificationService gstVerificationService;
    private final AppConfigRepo appConfigRepo;
    private final SupplierEquipmentImagesRepository supplierEquipmentImagesRepository;
    private final LeadItemMappingRepository leadItemMappingRepository;

    @Override
    @Transactional
    public SupplierResponseDTO validateOtpAndCreateOrUpdateSupplier(VerifyOtpRequest request) {
        User user = userRepo.findByPhoneNumber(request.getPhoneNumber()).orElseThrow(() -> new ResponseStatusException(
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
        SupplierResponseDTO supplierResponseDTO = SupplierDataMapper.mapPartialSupplierToResponseDTO(supplier);
        supplierResponseDTO.setToken(jwtService.generateToken(user));
        return supplierResponseDTO;
    }

    private Supplier createSupplier(User user) {
        Supplier supplier = new Supplier();
        supplier.setUser(user);
        supplier.setCurrentStep(RegistrationStep.GST_VERIFICATION);
        supplier.setProfileCompletionPercentage(10);
        supplier.setVerificationStatus(VerificationStatus.PENDING);
        return supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO verifyAndSaveGST(User user, String gstNumber) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        if (gstNumber.equalsIgnoreCase(supplier.getGstNumber())) {
            log.info("GST number already verified for supplier: {}", supplier.getSupplierId());
            return SupplierDataMapper.mapPartialSupplierToResponseDTO(supplier);
        }
        if (supplierRepository.findByGstNumber(gstNumber).isPresent()) {
            throw new RuntimeException("GST number already registered");
        }
        Optional<AppConfig> gstVerificationConfigDisabled = appConfigRepo.findByKey(AppConstant.GST_VERIFICATION_DISABLED);
        boolean gstVerificationDisabled = gstVerificationConfigDisabled.isPresent() && gstVerificationConfigDisabled.get().getValue().equalsIgnoreCase("true");
        if (gstVerificationDisabled) {
            log.info("Verifying GST for supplier is disabled: {}", supplier.getSupplierId());
            supplier.setGstNumber(gstNumber);
            supplier.setGstVerified(true);
            supplier.setCurrentStep(RegistrationStep.CATEGORY_SELECTION);
            supplier.setProfileCompletionPercentage(20);
            Supplier savedSupplier = supplierRepository.save(supplier);
            SupplierResponseDTO supplierResponseDTO = SupplierDataMapper.mapPartialSupplierToResponseDTO(savedSupplier);
            supplierResponseDTO.setBusinessName("Test Business Name");
            supplierResponseDTO.setRegisteredAddress("Test Registered Address");
            return supplierResponseDTO;
        } else {
            // Call GSTINCheck API
            log.info("Verifying GST for supplier: {}", supplier.getSupplierId());
            GstApiResponse gstResponse = gstVerificationService.verifyGst(gstNumber);
            GstData data = gstResponse.getData();
            supplier.setGstNumber(gstNumber);
            supplier.setGstVerified(true);
            // Auto-populate business name
            String businessName = (data.getTradeName() != null && !data.getTradeName().isBlank())
                ? data.getTradeName()
                : data.getLegalName();
            supplier.setBusinessName(businessName);
            // Auto-populate PAN from GSTIN (characters 3–12)
            supplier.setPanNumber(gstNumber.substring(2, 12));
            // Auto-populate business type
            if (data.getConstitutionOfBusiness() != null) {
                supplier.setBusinessType(mapToBusinessType(data.getConstitutionOfBusiness()));
            }
            // Auto-populate registered address
            if (data.getPrincipalAddress() != null) {
                Address registeredAddress = new Address();
                registeredAddress.setAddressLine(data.getPrincipalAddress().getFullAddress());
                if (data.getPrincipalAddress().getAddr() != null) {
                    AddressDetail addr = data.getPrincipalAddress().getAddr();
                    registeredAddress.setCity(addr.getDistrict());
                    registeredAddress.setState(addr.getState());
                    registeredAddress.setPincode(addr.getPincode());
                }
                registeredAddress.setAddressType(AddressType.REGISTERED);
                supplier.setRegisteredAddress(registeredAddress);
            }
        }
        supplier.setCurrentStep(RegistrationStep.CATEGORY_SELECTION);
        supplier.setProfileCompletionPercentage(20);
        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("GST verified and details auto-populated for supplier: {}", supplier.getSupplierId());
        return SupplierDataMapper.mapPartialSupplierToResponseDTO(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierResponseDTO selectEquipmentCategories(User user, List<Long> subcategoryIds) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        if (!RegistrationStep.CATEGORY_SELECTION.equals(supplier.getCurrentStep())) {
            throw new RuntimeException("Invalid Onboarding Step.");
        }
        List<Subcategory> subcategories = subcategoryRepo.findSubCategoryBySubcategoryIds(subcategoryIds);
        supplier.setCurrentStep(RegistrationStep.REGISTERED);
        supplier.setProfileCompletionPercentage(40);
        supplier.setSubcategories(subcategories);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return SupplierDataMapper.mapPartialSupplierToResponseDTO(savedSupplier);
    }

    @Override
    public SupplierResponseDTO getSupplierById(User user, long supplierId) {
        Supplier supplier = supplierRepository.findByUserAndSupplierId(user, supplierId).orElseThrow(() -> new RuntimeException("Supplier not found"));
        return SupplierDataMapper.mapPartialSupplierToResponseDTO(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponseDTO> getAllSuppliers() {
        return getAllSuppliers(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponseDTO> getAllSuppliers(VerificationStatus status) {
        log.info("Fetching suppliers for admin, status filter: {}", status);
        List<Supplier> suppliers = status == null
            ? supplierRepository.findByIsDeletedFalseOrderByCreatedDateDesc()
            : supplierRepository.findByVerificationStatusAndIsDeletedFalseOrderByCreatedDateDesc(status);
        return suppliers.stream()
            .map(SupplierDataMapper::mapPartialSupplierToResponseDTO)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponseDTO getSupplierAdminDetails(long supplierId) {
        log.info("Fetching admin supplier details: {}", supplierId);
        Supplier supplier = findActiveSupplier(supplierId);
        SupplierResponseDTO dto = SupplierDataMapper.mapAdminSupplierDetailToResponseDTO(supplier);
        if (!CollectionUtils.isEmpty(dto.getEquipmentList())) {
            List<Long> equipmentIds = dto.getEquipmentList().stream()
                .map(SupplierEquipmentDTO::getEquipmentId)
                .toList();
            List<SupplierEquipmentImageMetaDTO> metadata =
                supplierEquipmentImagesRepository.findMetadataByEquipmentIdIn(equipmentIds);
            SupplierDataMapper.applyImageMetadataToEquipment(dto.getEquipmentList(), metadata);
            dto.setIsEquipmentDocumentsAdded(dto.getEquipmentList().stream()
                .anyMatch(e -> Boolean.TRUE.equals(e.getIsEquipmentDocumentsAdded())));
            dto.setIsEquipmentImagesAdded(dto.getEquipmentList().stream()
                .anyMatch(e -> Boolean.TRUE.equals(e.getIsEquipmentImagesAdded())));
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierEquipmentImages getEquipmentImageById(long imageId) {
        return supplierEquipmentImagesRepository.findByImageIdAndIsDeletedFalse(imageId)
            .orElseThrow(() -> new RuntimeException("Image not found"));
    }

    @Override
    @Transactional
    public SupplierResponseDTO updateSupplier(long supplierId, SupplierRegistrationRequestDTO requestDTO) {
        log.info("Updating supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        supplier.setBusinessName(requestDTO.getBusinessName());
        supplier.setPanNumber(requestDTO.getPanNumber());

        Supplier updatedSupplier = supplierRepository.save(supplier);
        log.info("Supplier updated: {}", supplierId);
        return SupplierDataMapper.mapPartialSupplierToResponseDTO(updatedSupplier);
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
    public SupplierResponseDTO verifySupplier(long supplierId) {
        log.info("Verifying supplier: {}", supplierId);

        Supplier supplier = findActiveSupplier(supplierId);
        validateReadyForVerification(supplier);

        supplier.setVerificationStatus(VerificationStatus.VERIFIED);
        supplier.setIsActive(true);
        supplier.setVerificationNotes(null);

        Supplier saved = supplierRepository.save(supplier);
        return getSupplierAdminDetails(saved.getSupplierId());
    }

    @Override
    @Transactional
    public SupplierResponseDTO rejectSupplier(long supplierId, String notes) {
        log.info("Rejecting supplier: {} with notes: {}", supplierId, notes);

        Supplier supplier = findActiveSupplier(supplierId);

        supplier.setVerificationStatus(VerificationStatus.REJECTED);
        supplier.setVerificationNotes(notes);
        supplier.setIsActive(false);

        Supplier saved = supplierRepository.save(supplier);
        return getSupplierAdminDetails(saved.getSupplierId());
    }

    @Override
    @Transactional
    public SupplierResponseDTO requestMoreInfo(long supplierId, String notes) {
        log.info("Requesting more info from supplier: {}", supplierId);
        if (notes == null || notes.isBlank()) {
            throw new RuntimeException("Notes are required when requesting more information");
        }

        Supplier supplier = findActiveSupplier(supplierId);
        if (VerificationStatus.VERIFIED.equals(supplier.getVerificationStatus())) {
            throw new RuntimeException("Verified suppliers cannot be moved to needs-info; reject or leave verified");
        }

        supplier.setVerificationStatus(VerificationStatus.NEEDS_INFO);
        supplier.setVerificationNotes(notes.trim());
        // Keep portal accessible so the supplier can upload what was requested.
        supplier.setIsActive(true);

        Supplier saved = supplierRepository.save(supplier);
        return getSupplierAdminDetails(saved.getSupplierId());
    }

    private Supplier findActiveSupplier(long supplierId) {
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        if (Boolean.TRUE.equals(supplier.getIsDeleted())) {
            throw new RuntimeException("Supplier not found");
        }
        return supplier;
    }

    private void validateReadyForVerification(Supplier supplier) {
        if (supplier.getGstNumber() == null || supplier.getGstNumber().isBlank()
            || !Boolean.TRUE.equals(supplier.getGstVerified())) {
            throw new RuntimeException("Cannot verify supplier without a verified GST");
        }
        if (CollectionUtils.isEmpty(supplier.getSubcategories())) {
            throw new RuntimeException("Cannot verify supplier without equipment categories");
        }
        boolean hasDocuments = supplierEquipmentImagesRepository.existsDocumentsForSupplier(
            supplier.getSupplierId(),
            List.of(ImageType.RC, ImageType.INSURANCE, ImageType.OTHER)
        );
        if (!hasDocuments) {
            throw new RuntimeException("Cannot verify supplier without at least one equipment document (RC, insurance, or other)");
        }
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
    @Transactional
    public SupplierResponseDTO getSupplierDetails(User user) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        long unreadCount = leadItemMappingRepository.countBySupplierEquipment_SupplierAndIsReadFalse(supplier);
        SupplierResponseDTO supplierResponseDTO = SupplierDataMapper.mapSupplierDashboardDetailsToResponseDTO(supplier);
        supplierResponseDTO.setSupplierUnreadLeadsCount(unreadCount);
        return supplierResponseDTO;
    }
    private BusinessType mapToBusinessType(String ctb) {
        String upper = ctb.toUpperCase();
        if (upper.contains("PUBLIC"))
            return BusinessType.PUBLIC_LIMITED;
        if (upper.contains("PRIVATE") || upper.contains("LLP") || upper.contains("LIMITED"))
            return BusinessType.PRIVATE_LIMITED;
        if (upper.contains("PARTNER"))
            return BusinessType.PARTNERSHIP;
        return BusinessType.INDIVIDUAL;
    }

    @Transactional
    @Override
    public boolean markLeadAsRead(User user, Long leadItemId) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        LeadItemMapping mapping = leadItemMappingRepository.findByLeadItem_LeadItemIdAndSupplierEquipment_Supplier(leadItemId, supplier).orElseThrow(() -> new RuntimeException("Lead not found"));
        if (mapping.getIsRead() == null || !mapping.getIsRead()) {
            mapping.setIsRead(true);
            leadItemMappingRepository.save(mapping);
        }
        return true;
    }
}

