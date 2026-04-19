package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;

import java.util.List;

public interface SupplierEquipmentService {
    SupplierEquipmentDTO addEquipment(long supplierId, SupplierEquipmentDTO equipmentDTO);
    SupplierEquipmentDTO getEquipment(long equipmentId);
    List<SupplierEquipmentDTO> getSupplierEquipments(long supplierId);
    SupplierEquipmentDTO updateEquipment(long equipmentId, SupplierEquipmentDTO equipmentDTO);
    void deleteEquipment(long equipmentId);
}

