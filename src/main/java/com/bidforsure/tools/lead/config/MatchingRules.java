package com.bidforsure.tools.lead.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchingRules {

    /** Normalized state → list of bordering normalized state names. */
    private Map<String, List<String>> borderStates = new HashMap<>();

    /** Alias / abbreviation → canonical normalized state name. */
    private Map<String, String> stateAliases = new HashMap<>();

    /** Product/category keyword → preferred dense states (normalized). */
    private Map<String, List<String>> categoryDensityPreferStates = new HashMap<>();

    private List<CapacityEquivalenceRule> capacityEquivalence = new ArrayList<>();

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CapacityEquivalenceRule {
        private List<String> nameContains = new ArrayList<>();
        private String unit;
        private Double minCapacity;
        private Double maxCapacity;
        private List<String> modelContains = new ArrayList<>();
    }
}
