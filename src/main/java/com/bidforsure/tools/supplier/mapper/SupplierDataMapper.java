package com.bidforsure.tools.supplier.mapper;

import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.settings.repositories.AppConfigRepo;
import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.enums.*;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import com.bidforsure.tools.utils.DateDurationUtil;
import com.bidforsure.tools.utils.DateTimeUtils;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class SupplierDataMapper {
    private SupplierDataMapper () {
        // Private constructor to prevent instantiation
    }
    public static void mapToSupplierEquipment(Supplier supplier, SupplierEquipmentDTO supplierEquipmentDTO, SupplierEquipment equipment) {
        equipment.setSupplier(supplier);
        equipment.setManufacturingYear(supplierEquipmentDTO.getManufacturingYear());
        equipment.setQuantity(supplierEquipmentDTO.getQuantity());
        equipment.setBaseDailyRate(supplierEquipmentDTO.getBaseDailyRate());
        equipment.setIsAvailable(supplierEquipmentDTO.getIsAvailable());
        equipment.setAttachments(supplierEquipmentDTO.getAttachments());
        Address currentLocation = Optional.ofNullable(equipment.getCurrentLocationAddress()).orElseGet(Address::new);
        currentLocation.setAddressLine(supplierEquipmentDTO.getAddressLine1());
        currentLocation.setAddressType(AddressType.EQUIPMENT_LOCATION);
        currentLocation.setDistrict(supplierEquipmentDTO.getDistrict());
        currentLocation.setState(supplierEquipmentDTO.getState());
        currentLocation.setPincode(supplierEquipmentDTO.getPincode());
        currentLocation.setCity(supplierEquipmentDTO.getCity());
        equipment.setCurrentLocationAddress(currentLocation);
        if (supplierEquipmentDTO.getConditionStatus() != null) {
            equipment.setConditionStatus(ConditionStatus.valueOf(supplierEquipmentDTO.getConditionStatus()));
        }
        if (supplierEquipmentDTO.getEquipmentStatus() != null) {
            equipment.setEquipmentStatus(EquipmentStatus.valueOf(supplierEquipmentDTO.getEquipmentStatus()));
        }
    }

    public static SupplierEquipmentDTO mapToSupplierEquipmentDTO(SupplierEquipment equipment) {
        SupplierEquipmentDTO dto = mapEquipmentCoreToDTO(equipment);
        Set<ImageType> imageTypes = Optional.ofNullable(equipment.getImages()).orElse(Collections.emptyList()).stream()
            .map(SupplierEquipmentImages::getImageType)
            .collect(Collectors.toSet());
        dto.setIsEquipmentDocumentsAdded(imageTypes.contains(ImageType.RC) || imageTypes.contains(ImageType.INSURANCE) || imageTypes.contains(ImageType.OTHER));
        dto.setIsEquipmentImagesAdded(imageTypes.contains(ImageType.PRODUCT));
        return dto;
    }

    /**
     * Equipment fields without touching the images collection (avoids loading image_data LOBs).
     */
    public static SupplierEquipmentDTO mapEquipmentCoreToDTO(SupplierEquipment equipment) {
        SupplierEquipmentDTO dto = new SupplierEquipmentDTO();
        dto.setEquipmentId(equipment.getEquipmentId());
        dto.setManufacturingYear(equipment.getManufacturingYear());
        if (equipment.getMasterEquipment() != null) {
            MasterEquipment m = equipment.getMasterEquipment();
            dto.setMasterEquipmentId(m.getId());
            dto.setSubcategoryId(m.getSubcategory() != null ? m.getSubcategory().getId() : null);
            dto.setBrand(m.getBrand());
            dto.setModelNumber(m.getModel());
            dto.setCapacity(m.getCapacity());
            dto.setCapacityUnit(m.getUnit() != null ? m.getUnit().name() : null);
        }
        Address address = equipment.getCurrentLocationAddress();
        if (address != null) {
            dto.setAddressLine1(address.getAddressLine());
            dto.setCity(address.getCity());
            dto.setState(address.getState());
            dto.setDistrict(address.getDistrict());
            dto.setPincode(address.getPincode());
        }
        dto.setIsVerified(equipment.getIsVerified());
        dto.setVerificationNotes(equipment.getVerificationNotes());
        dto.setQuantity(equipment.getQuantity());
        dto.setBaseDailyRate(equipment.getBaseDailyRate());
        dto.setIsAvailable(equipment.getIsAvailable());
        dto.setAttachments(equipment.getAttachments());
        if (equipment.getConditionStatus() != null) {
            dto.setConditionStatus(equipment.getConditionStatus().toString());
        }
        if (equipment.getEquipmentStatus() != null) {
            dto.setEquipmentStatus(equipment.getEquipmentStatus().toString());
        }
        return dto;
    }

    public static SupplierEquipmentImageResponseDTO convertToEquipmentImageDTO(SupplierEquipmentImages image) {
        SupplierEquipmentImageResponseDTO dto = new SupplierEquipmentImageResponseDTO();
        dto.setImageId(image.getImageId());
        if (image.getEquipment() != null) {
            dto.setEquipmentId(image.getEquipment().getEquipmentId());
        }
        dto.setFileName(image.getFileName());
        dto.setContentType(image.getContentType());
        dto.setImageType(image.getImageType());
        dto.setImageData(image.getImageData());
        return dto;
    }

    public static SupplierEquipmentImageRequestDTO mapToEquipmentImageRequestDTO(long equipmentId, List<ImageType> imageTypes) {
        SupplierEquipmentImageRequestDTO dto = new SupplierEquipmentImageRequestDTO();
        dto.setEquipmentId(equipmentId);
        dto.setImageTypes(imageTypes);
        return dto;
    }

    public static SupplierResponseDTO mapSupplierDashboardDetailsToResponseDTO(Supplier supplier) {
        SupplierResponseDTO supplierResponseDTO = SupplierResponseDTO.builder()
            .supplierId(supplier.getSupplierId())
            .profileCompletionPercentage(supplier.getProfileCompletionPercentage())
            .isActive(supplier.getIsActive())
            .verificationStatus(supplier.getVerificationStatus())
            .fullName(supplier.getUser().getFullName())
            .isBusinessDetailsAdded(true)
            .isRegistered(RegistrationStep.REGISTERED.equals(supplier.getCurrentStep()))
            .isBankDetailsAdded(supplier.getBankDetails() != null)
            .build();
        if (!CollectionUtils.isEmpty(supplier.getEquipment())) {
            supplierResponseDTO.setIsEquipmentAdded(true);
            boolean hasDocumentsAdded = supplier.getEquipment().stream().anyMatch(equipment -> {
                Set<ImageType> imageTypes = equipment.getImages().stream().map(SupplierEquipmentImages::getImageType).collect(Collectors.toSet());
                return imageTypes.contains(ImageType.RC) || imageTypes.contains(ImageType.INSURANCE);
            });
            boolean hasImagesAdded = supplier.getEquipment().stream().anyMatch(equipment -> {
                Set<ImageType> imageTypes = equipment.getImages().stream().map(SupplierEquipmentImages::getImageType).collect(Collectors.toSet());
                return imageTypes.contains(ImageType.PRODUCT);
            });
            supplierResponseDTO.setIsEquipmentDocumentsAdded(hasDocumentsAdded);
            supplierResponseDTO.setIsEquipmentImagesAdded(hasImagesAdded);
        } else {
            supplierResponseDTO.setIsEquipmentAdded(false);
            supplierResponseDTO.setIsEquipmentDocumentsAdded(false);
        }
        if (supplier.getSubcategories() != null && !supplier.getSubcategories().isEmpty()) {
            supplierResponseDTO.setSubcategoryList(supplier.getSubcategories().stream()
                .map(subcategory -> SupplierSubCategoryDTO.builder()
                    .id(subcategory.getId())
                    .name(subcategory.getName())
                    .build())
                .collect(Collectors.toList()));
        }
        return supplierResponseDTO;
    }

    public static SupplierResponseDTO mapPartialSupplierToResponseDTO(Supplier supplier) {
        return SupplierResponseDTO.builder()
            .supplierId(supplier.getSupplierId())
            .businessName(supplier.getBusinessName())
            .businessType(supplier.getBusinessType())
            .gstNumber(supplier.getGstNumber())
            .gstVerified(supplier.getGstVerified())
            .isRegistered(RegistrationStep.REGISTERED.equals(supplier.getCurrentStep()))
            .panNumber(supplier.getPanNumber())
            .registeredAddress(supplier.getRegisteredAddress() != null ? supplier.getRegisteredAddress().getAddressLine() : "")
            .verificationStatus(supplier.getVerificationStatus())
            .verificationNotes(supplier.getVerificationNotes())
            .profileCompletionPercentage(supplier.getProfileCompletionPercentage())
            .isActive(supplier.getIsActive())
            .currentStep(RegistrationStep.REGISTERED.equals(supplier.getCurrentStep()) ? null : supplier.getCurrentStep())
            .phoneNumber(supplier.getUser().getPhoneNumber())
            .email(supplier.getUser().getEmail())
            .fullName(supplier.getUser().getFullName())
            .createdDate(supplier.getCreatedDate() != null ? DateTimeUtils.formatDate(supplier.getCreatedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .build();
    }

    public static SupplierResponseDTO mapAdminSupplierDetailToResponseDTO(Supplier supplier) {
        SupplierResponseDTO dto = mapPartialSupplierToResponseDTO(supplier);
        // Admin UI needs the real step even when REGISTERED (partial mapper nulls it for portal).
        dto.setCurrentStep(supplier.getCurrentStep());
        dto.setIsBusinessDetailsAdded(supplier.getBusinessName() != null && !supplier.getBusinessName().isBlank());

        if (supplier.getSubcategories() != null && !supplier.getSubcategories().isEmpty()) {
            dto.setSubcategoryList(supplier.getSubcategories().stream()
                .map(subcategory -> SupplierSubCategoryDTO.builder()
                    .id(subcategory.getId())
                    .name(subcategory.getName())
                    .build())
                .collect(Collectors.toList()));
        }

        if (supplier.getBankDetails() != null) {
            dto.setSupplierBankDetailsDTO(
                SupplierBankDetailsMapper.mapSupplierBankDetailsToResponseDTO(supplier.getBankDetails())
            );
        }

        // Equipment list + image flags are attached by the service via metadata queries (no LOBs).
        if (!CollectionUtils.isEmpty(supplier.getEquipment())) {
            List<SupplierEquipmentDTO> equipmentList = supplier.getEquipment().stream()
                .filter(equipment -> !Boolean.TRUE.equals(equipment.getIsDeleted()))
                .map(SupplierDataMapper::mapEquipmentCoreToDTO)
                .toList();
            dto.setEquipmentList(equipmentList);
            dto.setIsEquipmentAdded(!equipmentList.isEmpty());
        } else {
            dto.setEquipmentList(Collections.emptyList());
            dto.setIsEquipmentAdded(false);
            dto.setIsEquipmentDocumentsAdded(false);
            dto.setIsEquipmentImagesAdded(false);
        }

        return dto;
    }

    public static void applyImageMetadataToEquipment(
        List<SupplierEquipmentDTO> equipmentList,
        List<SupplierEquipmentImageMetaDTO> imageMetadata
    ) {
        if (CollectionUtils.isEmpty(equipmentList)) {
            return;
        }
        Map<Long, List<SupplierEquipmentImageMetaDTO>> byEquipment = Optional.ofNullable(imageMetadata)
            .orElse(Collections.emptyList())
            .stream()
            .collect(Collectors.groupingBy(SupplierEquipmentImageMetaDTO::getEquipmentId));

        for (SupplierEquipmentDTO equipment : equipmentList) {
            List<SupplierEquipmentImageMetaDTO> images =
                byEquipment.getOrDefault(equipment.getEquipmentId(), Collections.emptyList());
            equipment.setImages(images);
            Set<ImageType> types = images.stream()
                .map(SupplierEquipmentImageMetaDTO::getImageType)
                .collect(Collectors.toSet());
            equipment.setIsEquipmentDocumentsAdded(
                types.contains(ImageType.RC) || types.contains(ImageType.INSURANCE) || types.contains(ImageType.OTHER)
            );
            equipment.setIsEquipmentImagesAdded(types.contains(ImageType.PRODUCT));
        }
    }
}
