package com.bidforsure.tools.products.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.repositories.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MasterEquipmentServiceImpl implements MasterEquipmentService {

    private final MasterEquipmentRepository masterEquipmentRepository;
    private final ProductRepo productRepo;

    @Override
    @Transactional
    public MasterEquipment resolveOrCreate(Subcategory subcategory, String brand, String model,
                                           double capacity, CapacityUnit unit) {
        String key = buildNormalizedKey(subcategory.getId(), brand, model, capacity, unit);
        Optional<MasterEquipment> existing = masterEquipmentRepository.findByNormalizedKeyAndIsDeletedFalse(key);
        if (existing.isPresent()) {
            return existing.get();
        }

        MasterEquipment created = MasterEquipment.builder()
            .subcategory(subcategory)
            .brand(trim(brand))
            .model(trim(model))
            .capacity(capacity)
            .unit(unit)
            .normalizedKey(key)
            .build();

        var matches = productRepo.findMatchingRangeForSubcategoryAndCapacity(
            subcategory.getId(), capacity, PageRequest.of(0, 1));
        if (!matches.isEmpty()) {
            created.setProduct(matches.get(0));
        }

        LocalDateTime now = LocalDateTime.now();
        created.setCreatedDate(now);
        created.setModifiedDate(now);
        return masterEquipmentRepository.save(created);
    }

    public static String buildNormalizedKey(long subcategoryId, String brand, String model,
                                            double capacity, CapacityUnit unit) {
        return subcategoryId + ":" + normalizeToken(brand) + ":" + normalizeToken(model) + ":" + capacity + ":" + unit.name();
    }

    private static String normalizeToken(String s) {
        if (s == null) {
            return "";
        }
        return s.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "_");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
