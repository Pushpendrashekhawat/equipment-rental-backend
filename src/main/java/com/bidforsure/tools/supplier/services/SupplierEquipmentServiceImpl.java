package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.services.MasterEquipmentService;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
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

import java.util.List;
import java.util.Optional;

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
        equipmentDTO.setQuantity(equipmentDTO.getQuantity() != null ? equipmentDTO.getQuantity() : 1); // Default quantity to 1 if not provided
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
            dto.getBrand().trim().toUpperCase(),
            dto.getModelNumber().trim().toUpperCase(),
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

    @Override
    @Transactional
    public SupplierEquipmentDTO verifyEquipment(long equipmentId) {
        log.debug("Admin verifying equipment: {}", equipmentId);
        SupplierEquipment equipment = findActiveEquipment(equipmentId);
        boolean hasDocs = Optional.ofNullable(equipment.getImages()).orElse(List.of()).stream()
            .filter(img -> !Boolean.TRUE.equals(img.getIsDeleted()))
            .anyMatch(img -> img.getImageType() == ImageType.RC
                || img.getImageType() == ImageType.INSURANCE
                || img.getImageType() == ImageType.OTHER
                || img.getImageType() == ImageType.PRODUCT);
        if (!hasDocs) {
            throw new RuntimeException("Cannot verify equipment without documents or product images");
        }
        equipment.setIsVerified(true);
        equipment.setVerificationNotes(null);
        SupplierEquipment saved = equipmentRepository.save(equipment);
        log.debug("Equipment verified: {}", equipmentId);
        return SupplierDataMapper.mapToSupplierEquipmentDTO(saved);
    }

    @Override
    @Transactional
    public SupplierEquipmentDTO rejectEquipment(long equipmentId, String notes) {
        log.debug("Admin rejecting equipment: {}", equipmentId);
        SupplierEquipment equipment = findActiveEquipment(equipmentId);
        equipment.setIsVerified(false);
        equipment.setVerificationNotes(notes != null && !notes.isBlank() ? notes.trim() : null);
        SupplierEquipment saved = equipmentRepository.save(equipment);
        log.debug("Equipment rejected (unverified): {}", equipmentId);
        return SupplierDataMapper.mapToSupplierEquipmentDTO(saved);
    }

    private SupplierEquipment findActiveEquipment(long equipmentId) {
        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));
        if (Boolean.TRUE.equals(equipment.getIsDeleted())) {
            throw new RuntimeException("Equipment not found");
        }
        return equipment;
    }
}
