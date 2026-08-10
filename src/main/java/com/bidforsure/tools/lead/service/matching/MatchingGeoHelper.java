package com.bidforsure.tools.lead.service.matching;

import com.bidforsure.tools.lead.config.MatchingRules;
import com.bidforsure.tools.lead.config.MatchingRulesLoader;
import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.models.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Location normalization, geo-ring classification, and product capacity-range helpers.
 * Capacity eligibility uses Product.min/max only (no speculative category seed rules).
 */
@Component
@RequiredArgsConstructor
public class MatchingGeoHelper {

    private final MatchingRulesLoader matchingRulesLoader;

    public String normalizeState(String state) {
        if (!StringUtils.hasText(state)) {
            return null;
        }
        String key = state.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        MatchingRules rules = matchingRulesLoader.getRules();
        return rules.getStateAliases().getOrDefault(key, key);
    }

    public String normalizeCity(String city) {
        if (!StringUtils.hasText(city)) {
            return null;
        }
        return city.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    public String normalizePincode(String pincode) {
        if (!StringUtils.hasText(pincode)) {
            return null;
        }
        return pincode.trim();
    }

    public Address resolveSupplierLocation(Address equipmentLocation, Address supplierRegisteredAddress) {
        if (equipmentLocation != null && hasUsableLocation(equipmentLocation)) {
            return equipmentLocation;
        }
        return supplierRegisteredAddress;
    }

    public boolean hasUsableLocation(Address address) {
        return address != null
            && (StringUtils.hasText(address.getPincode())
            || StringUtils.hasText(address.getCity())
            || StringUtils.hasText(address.getState()));
    }

    /**
     * Classify how far a supplier location is from the jobsite.
     * CITY requires same city and same state (avoids cross-state city-name collisions).
     */
    public GeoRing classifyRing(Address jobsite, Address supplierLocation) {
        if (jobsite == null || supplierLocation == null) {
            return GeoRing.NATIONAL;
        }

        String jobPin = normalizePincode(jobsite.getPincode());
        String supplierPin = normalizePincode(supplierLocation.getPincode());
        if (jobPin != null && jobPin.equals(supplierPin)) {
            return GeoRing.PINCODE;
        }

        String jobState = normalizeState(jobsite.getState());
        String supplierState = normalizeState(supplierLocation.getState());
        String jobCity = normalizeCity(jobsite.getCity());
        String supplierCity = normalizeCity(supplierLocation.getCity());
        if (jobCity != null && jobCity.equals(supplierCity)
            && jobState != null && jobState.equals(supplierState)) {
            return GeoRing.CITY;
        }

        if (jobState != null && jobState.equals(supplierState)) {
            return GeoRing.STATE;
        }

        if (jobState != null && supplierState != null) {
            List<String> borders = matchingRulesLoader.getRules()
                .getBorderStates()
                .getOrDefault(jobState, Collections.emptyList());
            if (borders.stream().map(this::normalizeState).anyMatch(supplierState::equals)) {
                return GeoRing.BORDER_STATES;
            }
        }

        return GeoRing.NATIONAL;
    }

    /**
     * Capacity eligibility from Product min/max, or exact capacity when set on the lead item.
     */
    public boolean matchesCapacityRange(Product product, MasterEquipment masterEquipment) {
        return matchesCapacityRange(product, masterEquipment, null, null);
    }

    /**
     * @param exactCapacity lead-item exact demand (null = use product band)
     * @param exactUnit     unit for exact demand (null = product unit)
     */
    public boolean matchesCapacityRange(Product product, MasterEquipment masterEquipment,
                                        Double exactCapacity, CapacityUnit exactUnit) {
        if (product == null || masterEquipment == null) {
            return false;
        }

        CapacityUnit demandUnit = exactUnit != null ? exactUnit : product.getCapacityUnit();
        if (demandUnit != null
            && masterEquipment.getUnit() != null
            && demandUnit != masterEquipment.getUnit()) {
            return false;
        }

        Double min;
        Double max;
        if (exactCapacity != null) {
            min = exactCapacity;
            max = exactCapacity;
        } else {
            min = product.getMinCapacity();
            max = product.getMaxCapacity();
        }
        Double capacity = masterEquipment.getCapacity();
        if (min == null && max == null) {
            return true;
        }
        if (capacity == null) {
            return true;
        }
        if (min != null && capacity < min) {
            return false;
        }
        if (max != null && capacity > max) {
            return false;
        }
        return true;
    }

    public boolean matchesBrandPreference(String preferredBrand, String preferredModel, MasterEquipment masterEquipment) {
        if (!StringUtils.hasText(preferredBrand) && !StringUtils.hasText(preferredModel)) {
            return true;
        }
        if (masterEquipment == null) {
            return false;
        }
        String brand = masterEquipment.getBrand() == null ? "" : masterEquipment.getBrand().toLowerCase(Locale.ROOT);
        String model = masterEquipment.getModel() == null ? "" : masterEquipment.getModel().toLowerCase(Locale.ROOT);

        if (StringUtils.hasText(preferredBrand)) {
            String prefBrand = preferredBrand.trim().toLowerCase(Locale.ROOT);
            if (!brand.contains(prefBrand) && !prefBrand.contains(brand)) {
                return false;
            }
        }
        if (StringUtils.hasText(preferredModel)) {
            String prefModel = preferredModel.trim().toLowerCase(Locale.ROOT);
            if (!model.contains(prefModel) && !prefModel.contains(model)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Year preference formats: {@code 2020}, {@code 2020+}, {@code 2018-2022}.
     * Returns true when preference is blank (no constraint).
     */
    public boolean matchesYearPreference(String preferredYear, Integer manufacturingYear) {
        if (!StringUtils.hasText(preferredYear)) {
            return true;
        }
        if (manufacturingYear == null) {
            return false;
        }
        String raw = preferredYear.trim();
        try {
            if (raw.endsWith("+")) {
                int minYear = Integer.parseInt(raw.substring(0, raw.length() - 1).trim());
                return manufacturingYear >= minYear;
            }
            if (raw.contains("-")) {
                String[] parts = raw.split("-", 2);
                int minYear = Integer.parseInt(parts[0].trim());
                int maxYear = Integer.parseInt(parts[1].trim());
                return manufacturingYear >= minYear && manufacturingYear <= maxYear;
            }
            return manufacturingYear == Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public int yearPreferenceBoost(String preferredYear, Integer manufacturingYear) {
        if (!StringUtils.hasText(preferredYear)) {
            return 0;
        }
        return matchesYearPreference(preferredYear, manufacturingYear) ? 30 : 0;
    }

    public int capacityClosenessScore(Product product, MasterEquipment masterEquipment) {
        return capacityClosenessScore(product, masterEquipment, null);
    }

    public int capacityClosenessScore(Product product, MasterEquipment masterEquipment, Double exactCapacity) {
        if (product == null || masterEquipment == null || masterEquipment.getCapacity() == null) {
            return 0;
        }
        double target;
        if (exactCapacity != null) {
            target = exactCapacity;
        } else {
            Double min = product.getMinCapacity();
            Double max = product.getMaxCapacity();
            if (min != null && max != null) {
                target = (min + max) / 2.0;
            } else if (min != null) {
                target = min;
            } else if (max != null) {
                target = max;
            } else {
                return 0;
            }
        }
        double delta = Math.abs(masterEquipment.getCapacity() - target);
        return (int) Math.max(0, 20 - delta);
    }

    public Set<String> borderStatesFor(String state) {
        String normalized = normalizeState(state);
        if (normalized == null) {
            return Collections.emptySet();
        }
        return matchingRulesLoader.getRules().getBorderStates()
            .getOrDefault(normalized, Collections.emptyList())
            .stream()
            .map(this::normalizeState)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }
}
