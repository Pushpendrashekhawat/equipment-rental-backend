package com.bidforsure.tools.lead.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Getter
@Component
@RequiredArgsConstructor
@Slf4j
public class MatchingRulesLoader {

    private final MatchingProperties matchingProperties;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    private MatchingRules rules = new MatchingRules();

    @PostConstruct
    public void load() {
        try {
            Resource resource = resourceLoader.getResource(matchingProperties.getRulesResource());
            if (!resource.exists()) {
                log.warn("Matching rules resource not found: {} — using empty defaults", matchingProperties.getRulesResource());
                return;
            }
            rules = objectMapper.readValue(resource.getInputStream(), MatchingRules.class);
            log.info("Loaded matching rules: borderStates={}, stateAliases={} (capacity uses Product min/max only)",
                rules.getBorderStates().size(),
                rules.getStateAliases().size());
        } catch (Exception e) {
            log.error("Failed to load matching rules from {}", matchingProperties.getRulesResource(), e);
            rules = new MatchingRules();
        }
    }
}
