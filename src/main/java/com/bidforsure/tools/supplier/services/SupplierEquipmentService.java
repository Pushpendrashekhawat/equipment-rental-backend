package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.users.models.User;

import java.util.List;

public interface SupplierEquipmentService {
    SupplierEquipmentDTO addOrUpdateEquipment(User user, SupplierEquipmentDTO equipmentDTO);
    SupplierEquipmentDTO getEquipment(long equipmentId);
    List<SupplierEquipmentDTO> getSupplierEquipments(User user);
    void deleteEquipment(User user, long equipmentId);
}

