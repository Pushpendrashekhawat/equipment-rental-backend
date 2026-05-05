package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.services.MasterEquipmentService;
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
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentServiceImpl implements SupplierEquipmentService {

    private final SupplierEquipmentRepository equipmentRepository;
    private final SupplierRepository supplierRepository;
    private final SubcategoryRepo subcategoryRepo;
    private final MasterEquipmentRepository masterEquipmentRepository;
    private final MasterEquipmentService masterEquipmentService;

    @Override
    @Transactional
    public SupplierEquipmentDTO addEquipment(long supplierId, SupplierEquipmentDTO equipmentDTO) {
        log.info("Adding equipment for supplier: {}", supplierId);
        validateRequiredCreateFields(equipmentDTO);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        SupplierEquipment equipment = new SupplierEquipment();
        equipment.setSupplier(supplier);
        equipment.setMasterEquipment(resolveMasterEquipment(equipmentDTO));

        Address currentLocation = new Address();
        currentLocation.setAddressLine(equipmentDTO.getCurrentLocationAddress());
        currentLocation.setAddressType(AddressType.EQUIPMENT_LOCATION);
        equipment.setCurrentLocationAddress(currentLocation);

        equipment.setManufacturingYear(equipmentDTO.getManufacturingYear());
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

    private void validateRequiredCreateFields(SupplierEquipmentDTO dto) {
        if (!StringUtils.hasText(dto.getCurrentLocationAddress())) {
            throw new RuntimeException("Location address is required");
        }
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        if (dto.getBaseDailyRate() == null || dto.getBaseDailyRate() <= 0) {
            throw new RuntimeException("Daily rate must be greater than 0");
        }
        if (dto.getIsAvailable() == null) {
            throw new RuntimeException("Availability status is required");
        }

        boolean hasMasterRef = dto.getMasterEquipmentId() != null;
        boolean hasMasterCreateFields = dto.getSubcategoryId() != null
            && StringUtils.hasText(dto.getBrand())
            && StringUtils.hasText(dto.getModelNumber())
            && dto.getCapacity() != null
            && StringUtils.hasText(dto.getCapacityUnit());
        if (!hasMasterRef && !hasMasterCreateFields) {
            throw new RuntimeException(
                "Provide masterEquipmentId or full master fields: subcategoryId, brand, modelNumber, capacity, capacityUnit");
        }
    }

    private MasterEquipment resolveMasterEquipment(SupplierEquipmentDTO dto) {
        if (dto.getMasterEquipmentId() != null) {
            return masterEquipmentRepository.findById(dto.getMasterEquipmentId())
                .orElseThrow(() -> new RuntimeException("Master equipment not found"));
        }
        if (dto.getSubcategoryId() == null
            || !StringUtils.hasText(dto.getBrand())
            || !StringUtils.hasText(dto.getModelNumber())
            || dto.getCapacity() == null
            || !StringUtils.hasText(dto.getCapacityUnit())) {
            throw new RuntimeException(
                "To create master equipment provide subcategoryId, brand, modelNumber, capacity, capacityUnit");
        }
        Subcategory subcategory = subcategoryRepo.findById(dto.getSubcategoryId())
            .orElseThrow(() -> new RuntimeException("Subcategory not found: " + dto.getSubcategoryId()));
        CapacityUnit unit = CapacityUnit.valueOf(dto.getCapacityUnit().trim().toUpperCase());
        return masterEquipmentService.resolveOrCreate(
            subcategory,
            dto.getBrand().trim(),
            dto.getModelNumber().trim(),
            dto.getCapacity(),
            unit
        );
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierEquipmentDTO getEquipment(long equipmentId) {
        log.info("Fetching equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        return mapToDTO(equipment);
    }

    @Override
    @Transactional(readOnly = true)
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

        if (equipmentDTO.getMasterEquipmentId() != null
            || equipmentDTO.getSubcategoryId() != null
            || StringUtils.hasText(equipmentDTO.getBrand())
            || StringUtils.hasText(equipmentDTO.getModelNumber())
            || equipmentDTO.getCapacity() != null
            || StringUtils.hasText(equipmentDTO.getCapacityUnit())) {
            equipment.setMasterEquipment(resolveMasterEquipment(equipmentDTO));
        }
        if (equipmentDTO.getManufacturingYear() != null) {
            equipment.setManufacturingYear(equipmentDTO.getManufacturingYear());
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
