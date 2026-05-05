package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.MasterEquipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MasterEquipmentRepository extends JpaRepository<MasterEquipment, Long> {

    Optional<MasterEquipment> findByNormalizedKeyAndIsDeletedFalse(String normalizedKey);
}
