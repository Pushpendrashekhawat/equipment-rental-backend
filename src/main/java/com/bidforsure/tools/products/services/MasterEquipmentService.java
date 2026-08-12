package com.bidforsure.tools.products.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;

public interface MasterEquipmentService {

    MasterEquipment resolveOrCreate(Subcategory subcategory, String brand, String model,
                                   double capacity, CapacityUnit unit);
}
