package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.models.Supplier;

import java.util.List;
import java.util.Optional;

public interface SupplierService {

    // Onboarding Steps
    SupplierResponseDTO initiateMobileRegistration(String phoneNumber);

    SupplierResponseDTO verifyAndSaveGST(long supplierId, String gstNumber);

    SupplierResponseDTO saveBusinessDetails(long supplierId, SupplierRegistrationRequestDTO requestDTO);

    SupplierResponseDTO selectEquipmentCategories(long supplierId, List<Long> subcategoryIds);

    SupplierResponseDTO saveBankDetails(long supplierId, SupplierBankDetailsDTO bankDetailsDTO);

    SupplierResponseDTO addEquipment(long supplierId, SupplierEquipmentDTO equipmentDTO);

    // CRUD Operations
    SupplierResponseDTO getSupplierById(long supplierId);

    List<SupplierResponseDTO> getAllSuppliers();

    SupplierResponseDTO updateSupplier(long supplierId, SupplierRegistrationRequestDTO requestDTO);

    void deleteSupplier(long supplierId);

    // Verification and Status
    Supplier verifySupplier(long supplierId);

    Supplier rejectSupplier(long supplierId, String notes);

    SupplierOnboardingStepDTO getOnboardingProgress(long supplierId);

    // Lookup
    Optional<Supplier> findByGstNumber(String gstNumber);

    Optional<Supplier> findByPanNumber(String panNumber);

    Optional<Supplier> findByUserId(long userId);

    SupplierResponseDTO getSupplierByPhoneNumber(String phoneNumber);
}

