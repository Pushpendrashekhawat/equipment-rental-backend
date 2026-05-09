package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.auth.request.VerifyOtpRequest;
import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.users.models.User;

import java.util.List;
import java.util.Optional;

public interface SupplierService {

    // Onboarding Steps
    SupplierResponseDTO validateOtpAndCreateOrUpdateSupplier(VerifyOtpRequest request);

    SupplierResponseDTO verifyAndSaveGST(long supplierId, String gstNumber);

    SupplierResponseDTO selectEquipmentCategories(long supplierId, List<Long> subcategoryIds);
    // CRUD Operations
    SupplierResponseDTO getSupplierById(long supplierId);

    List<SupplierResponseDTO> getAllSuppliers();

    SupplierResponseDTO updateSupplier(long supplierId, SupplierRegistrationRequestDTO requestDTO);

    void deleteSupplier(long supplierId);

    // Verification and Status
    Supplier verifySupplier(long supplierId);

    Supplier rejectSupplier(long supplierId, String notes);

    SupplierOnboardingStepDTO getOnboardingProgress(long supplierId);

    SupplierResponseDTO getSupplierDetails(User user);
}

