package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.users.models.User;

import java.util.List;

public interface SupplierEquipmentService {
    SupplierEquipmentDTO addEquipment(User user, SupplierEquipmentDTO equipmentDTO);
    SupplierEquipmentDTO getEquipment(long equipmentId);
    List<SupplierEquipmentDTO> getSupplierEquipments(User user);
    SupplierEquipmentDTO updateEquipment(long equipmentId, SupplierEquipmentDTO equipmentDTO);
    void deleteEquipment(long equipmentId);
}

