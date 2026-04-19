package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentPricingDTO;
import com.bidforsure.tools.supplier.enums.PricingType;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentPricing;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentPricingRepository;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentPricingServiceImpl implements SupplierEquipmentPricingService {

    private final SupplierEquipmentPricingRepository pricingRepository;
    private final SupplierEquipmentRepository equipmentRepository;

    @Override
    @Transactional
    public SupplierEquipmentPricingDTO addPricing(long equipmentId, SupplierEquipmentPricingDTO pricingDTO) {
        log.info("Adding pricing for equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        SupplierEquipmentPricing pricing = new SupplierEquipmentPricing();
        pricing.setEquipment(equipment);
        pricing.setPricingType(PricingType.valueOf(pricingDTO.getPricingType()));
        pricing.setRate(pricingDTO.getRate());
        pricing.setMinimumDays(pricingDTO.getMinimumDays());
        pricing.setDiscountPercentage(pricingDTO.getDiscountPercentage() != null ? pricingDTO.getDiscountPercentage() : 0.0);
        pricing.setDiscountRate(pricingDTO.getDiscountRate());
        pricing.setIsActive(pricingDTO.getIsActive());
        pricing.setValidFrom(pricingDTO.getValidFrom());
        pricing.setValidTill(pricingDTO.getValidTill());
        pricing.setCreatedDate(LocalDateTime.now());
        pricing.setModifiedDate(LocalDateTime.now());

        SupplierEquipmentPricing saved = pricingRepository.save(pricing);
        log.info("Pricing added for equipment: {} with ID: {}", equipmentId, saved.getPricingId());
        return mapToDTO(saved);
    }

    @Override
    public SupplierEquipmentPricingDTO getPricing(long pricingId) {
        log.info("Fetching pricing: {}", pricingId);

        SupplierEquipmentPricing pricing = pricingRepository.findById(pricingId)
            .orElseThrow(() -> new RuntimeException("Pricing not found"));

        return mapToDTO(pricing);
    }

    @Override
    public List<SupplierEquipmentPricingDTO> getEquipmentPricing(long equipmentId) {
        log.info("Fetching pricing for equipment: {}", equipmentId);

        SupplierEquipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found"));

        return pricingRepository.findByEquipment(equipment)
            .stream()
            .map(this::mapToDTO)
            .toList();
    }

    @Override
    @Transactional
    public SupplierEquipmentPricingDTO updatePricing(long pricingId, SupplierEquipmentPricingDTO pricingDTO) {
        log.info("Updating pricing: {}", pricingId);

        SupplierEquipmentPricing pricing = pricingRepository.findById(pricingId)
            .orElseThrow(() -> new RuntimeException("Pricing not found"));

        pricing.setPricingType(PricingType.valueOf(pricingDTO.getPricingType()));
        pricing.setRate(pricingDTO.getRate());
        pricing.setMinimumDays(pricingDTO.getMinimumDays());
        pricing.setDiscountPercentage(pricingDTO.getDiscountPercentage());
        pricing.setDiscountRate(pricingDTO.getDiscountRate());
        pricing.setIsActive(pricingDTO.getIsActive());
        pricing.setValidFrom(pricingDTO.getValidFrom());
        pricing.setValidTill(pricingDTO.getValidTill());
        pricing.setModifiedDate(LocalDateTime.now());

        SupplierEquipmentPricing updated = pricingRepository.save(pricing);
        log.info("Pricing updated: {}", pricingId);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void deletePricing(long pricingId) {
        log.info("Deleting pricing: {}", pricingId);

        SupplierEquipmentPricing pricing = pricingRepository.findById(pricingId)
            .orElseThrow(() -> new RuntimeException("Pricing not found"));

        pricingRepository.delete(pricing);
        log.info("Pricing deleted: {}", pricingId);
    }

    private SupplierEquipmentPricingDTO mapToDTO(SupplierEquipmentPricing pricing) {
        SupplierEquipmentPricingDTO dto = new SupplierEquipmentPricingDTO();
        dto.setPricingType(pricing.getPricingType().toString());
        dto.setRate(pricing.getRate());
        dto.setMinimumDays(pricing.getMinimumDays());
        dto.setDiscountPercentage(pricing.getDiscountPercentage());
        dto.setDiscountRate(pricing.getDiscountRate());
        dto.setIsActive(pricing.getIsActive());
        dto.setValidFrom(pricing.getValidFrom());
        dto.setValidTill(pricing.getValidTill());
        return dto;
    }
}

