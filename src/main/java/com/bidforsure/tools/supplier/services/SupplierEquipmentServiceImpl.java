package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.enums.ConditionStatus;
import com.bidforsure.tools.supplier.enums.EquipmentStatus;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentServiceImpl implements SupplierEquipmentService {

    private final SupplierEquipmentRepository equipmentRepository;
    private final SupplierRepository supplierRepository;

    @Override
    @Transactional
    public SupplierEquipmentDTO addEquipment(long supplierId, SupplierEquipmentDTO equipmentDTO) {
        log.info("Adding equipment for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        SupplierEquipment equipment = new SupplierEquipment();
        equipment.setSupplier(supplier);
        equipment.setSubCategory(equipmentDTO.getSubCategory());
        equipment.setEquipmentType(equipmentDTO.getEquipmentType());
        equipment.setBrand(equipmentDTO.getBrand());
        equipment.setManufacturingYear(equipmentDTO.getManufacturingYear());
        equipment.setModelNumber(equipmentDTO.getModelNumber());

        // Create current location address
        Address currentLocation = new Address();
        currentLocation.setAddressLine(equipmentDTO.getCurrentLocationAddress());
        currentLocation.setAddressType(AddressType.EQUIPMENT_LOCATION);
        equipment.setCurrentLocationAddress(currentLocation);

        equipment.setQuantity(equipmentDTO.getQuantity());
        equipment.setBaseDailyRate(equipmentDTO.getBaseDailyRate());
        equipment.setIsAvailable(equipmentDTO.getIsAvailable());

        if (equipmentDTO.getConditionStatus() != null) {
            equipment.setConditionStatus(ConditionStatus.valueOf(equipmentDTO.getConditionStatus()));
        }
        if (equipmentDTO.getEquipmentStatus() != null) {
            equipment.setEquipmentStatus(EquipmentStatus.valueOf(equipmentDTO.getEquipmentStatus()));
        }

        equipment.setRcDocumentUrl(equipmentDTO.getRcDocumentUrl());
        equipment.setInsuranceDocumentUrl(equipmentDTO.getInsuranceDocumentUrl());
        equipment.setCreatedDate(LocalDateTime.now());
        equipment.setModifiedDate(LocalDateTime.now());

        SupplierEquipment saved = equipmentRepository.save(equipment);
        log.info("Equipment added for supplier: {} with ID: {}", supplierId, saved.getEquipmentId());
        return mapToDTO(saved);
    }

    @Override
    public SupplierEquipmentDTO getEquipment(long equipmentId) {
        log.info("Fetching equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        return mapToDTO(equipment);
    }

    @Override
    public List<SupplierEquipmentDTO> getSupplierEquipments(long supplierId) {
        log.info("Fetching all equipment for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        return equipmentRepository.findBySupplier(supplier)
            .stream()
            .map(this::mapToDTO)
            .toList();
    }

    @Override
    @Transactional
    public SupplierEquipmentDTO updateEquipment(long equipmentId, SupplierEquipmentDTO equipmentDTO) {
        log.info("Updating equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if (equipmentDTO.getSubCategory() != null) {
            equipment.setSubCategory(equipmentDTO.getSubCategory());
        }
        if (equipmentDTO.getEquipmentType() != null) {
            equipment.setEquipmentType(equipmentDTO.getEquipmentType());
        }
        if (equipmentDTO.getBrand() != null) {
            equipment.setBrand(equipmentDTO.getBrand());
        }
        if (equipmentDTO.getManufacturingYear() != null) {
            equipment.setManufacturingYear(equipmentDTO.getManufacturingYear());
        }
        if (equipmentDTO.getModelNumber() != null) {
            equipment.setModelNumber(equipmentDTO.getModelNumber());
        }
        if (equipmentDTO.getQuantity() != null) {
            equipment.setQuantity(equipmentDTO.getQuantity());
        }
        if (equipmentDTO.getBaseDailyRate() != null) {
            equipment.setBaseDailyRate(equipmentDTO.getBaseDailyRate());
        }
        if (equipmentDTO.getIsAvailable() != null) {
            equipment.setIsAvailable(equipmentDTO.getIsAvailable());
        }
        if (equipmentDTO.getConditionStatus() != null) {
            equipment.setConditionStatus(ConditionStatus.valueOf(equipmentDTO.getConditionStatus()));
        }
        if (equipmentDTO.getEquipmentStatus() != null) {
            equipment.setEquipmentStatus(EquipmentStatus.valueOf(equipmentDTO.getEquipmentStatus()));
        }
        if (equipmentDTO.getRcDocumentUrl() != null) {
            equipment.setRcDocumentUrl(equipmentDTO.getRcDocumentUrl());
        }
        if (equipmentDTO.getInsuranceDocumentUrl() != null) {
            equipment.setInsuranceDocumentUrl(equipmentDTO.getInsuranceDocumentUrl());
        }

        equipment.setModifiedDate(LocalDateTime.now());

        SupplierEquipment updated = equipmentRepository.save(equipment);
        log.info("Equipment updated: {}", equipmentId);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteEquipment(long equipmentId) {
        log.info("Deleting equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        equipment.setIsDeleted(true);
        equipmentRepository.save(equipment);
        log.info("Equipment deleted (soft): {}", equipmentId);
    }

    private SupplierEquipmentDTO mapToDTO(SupplierEquipment equipment) {
        SupplierEquipmentDTO dto = new SupplierEquipmentDTO();
        dto.setEquipmentId(equipment.getEquipmentId());
        dto.setSubCategory(equipment.getSubCategory());
        dto.setEquipmentType(equipment.getEquipmentType());
        dto.setBrand(equipment.getBrand());
        dto.setManufacturingYear(equipment.getManufacturingYear());
        dto.setModelNumber(equipment.getModelNumber());

        if (equipment.getCurrentLocationAddress() != null) {
            dto.setCurrentLocationAddress(equipment.getCurrentLocationAddress().getAddressLine());
        }

        dto.setQuantity(equipment.getQuantity());
        dto.setBaseDailyRate(equipment.getBaseDailyRate());
        dto.setIsAvailable(equipment.getIsAvailable());

        if (equipment.getConditionStatus() != null) {
            dto.setConditionStatus(equipment.getConditionStatus().toString());
        }
        if (equipment.getEquipmentStatus() != null) {
            dto.setEquipmentStatus(equipment.getEquipmentStatus().toString());
        }

        dto.setRcDocumentUrl(equipment.getRcDocumentUrl());
        dto.setInsuranceDocumentUrl(equipment.getInsuranceDocumentUrl());

        return dto;
    }
}



