package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentPricingDTO;

import java.util.List;

public interface SupplierEquipmentPricingService {
    SupplierEquipmentPricingDTO addPricing(long equipmentId, SupplierEquipmentPricingDTO pricingDTO);
    SupplierEquipmentPricingDTO getPricing(long pricingId);
    List<SupplierEquipmentPricingDTO> getEquipmentPricing(long equipmentId);
    SupplierEquipmentPricingDTO updatePricing(long pricingId, SupplierEquipmentPricingDTO pricingDTO);
    void deletePricing(long pricingId);
}

