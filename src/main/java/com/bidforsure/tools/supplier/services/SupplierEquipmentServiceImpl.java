package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.services.MasterEquipmentService;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.enums.ConditionStatus;
import com.bidforsure.tools.supplier.enums.EquipmentStatus;
import com.bidforsure.tools.supplier.mapper.SupplierDataMapper;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.supplier.util.SupplierUtil;
import com.bidforsure.tools.users.models.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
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
    private final LeadItemMappingRepository leadItemMappingRepository;

    @Override
    @Transactional
    public SupplierEquipmentDTO addOrUpdateEquipment(User user, SupplierEquipmentDTO equipmentDTO) {
        log.info("Adding equipment for supplier: {}", user);
        validateRequiredCreateFields(equipmentDTO);
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipment equipment = equipmentDTO.getEquipmentId() != null ?
            equipmentRepository.findByEquipmentIdAndSupplier(equipmentDTO.getEquipmentId(), supplier).orElseThrow(() -> new RuntimeException("Equipment not found"))
            : new SupplierEquipment();
        if (equipmentDTO.getEquipmentId() != null) {
            leadItemMappingRepository.findBySupplierEquipment(equipment).forEach(leadItemMappingRepository::delete);
        }
        SupplierDataMapper.mapToSupplierEquipment(supplier, equipmentDTO, equipment);
        equipment.setMasterEquipment(resolveMasterEquipment(equipmentDTO));
        SupplierEquipment saved = equipmentRepository.save(equipment);
        if (!CollectionUtils.isEmpty(supplier.getEquipment()) && supplier.getEquipment().size() == 1 && equipmentDTO.getEquipmentId() == null) {
            SupplierUtil.setProfileCompletion(supplier);
            supplierRepository.save(supplier);
        }
        log.info("Equipment added for supplier: {} with ID: {}", user, saved.getEquipmentId());
        return SupplierDataMapper.mapToSupplierEquipmentDTO(saved);
    }

    private void validateRequiredCreateFields(SupplierEquipmentDTO dto) {
        if (!StringUtils.hasText(dto.getAddressLine1())) {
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
        return SupplierDataMapper.mapToSupplierEquipmentDTO(equipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierEquipmentDTO> getSupplierEquipments(User user) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        return equipmentRepository.findBySupplier(supplier).stream().filter(s -> !Boolean.TRUE.equals(s.getIsDeleted()))
            .map(SupplierDataMapper::mapToSupplierEquipmentDTO)
            .toList();
    }

    @Override
    @Transactional
    public void deleteEquipment(User user, long equipmentId) {
        log.info("Deleting equipment: {}", equipmentId);
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierEquipment equipment = equipmentRepository.findByEquipmentIdAndSupplier(equipmentId, supplier).orElseThrow(() -> new RuntimeException("Equipment not found"));
        leadItemMappingRepository.findBySupplierEquipment(equipment).forEach(leadItemMappingRepository::delete);
        equipmentRepository.delete(equipment);
        log.info("Equipment deleted : {}", equipmentId);
    }
}
