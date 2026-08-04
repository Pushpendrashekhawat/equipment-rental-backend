package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.config.MatchingProperties;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * SLA-driven auto-expansion for supplier matching (hybrid with ops rematch).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierMatchingSchedulerService {

    private final LeadItemRepository leadItemRepository;
    private final LeadSupplierMatchingService leadSupplierMatchingService;
    private final MatchingProperties matchingProperties;

    private static final int PAGE_SIZE = 50;
    private static final long MAX_EXECUTION_TIME_MS = 20 * 60 * 1000;

    /**
     * Runs every 15 minutes: expands matches that passed responseTimeout without enough quotes.
     * Also runs an initial match for QUALIFIED items that were never matched.
     */
    @Scheduled(fixedRate = 900000, initialDelay = 60000)
    public void scheduleLeadSupplierMatchingExpand() {
        long executionStart = System.currentTimeMillis();
        log.info("Scheduled lead-supplier matching expand started (timeoutHours={})",
            matchingProperties.getResponseTimeoutHours());

        int totalExpanded = 0;
        int totalSkipped = 0;
        int totalErrors = 0;
        int currentPage = 0;

        try {
            for (currentPage = 0; currentPage < Integer.MAX_VALUE; currentPage++) {
                if (System.currentTimeMillis() - executionStart > MAX_EXECUTION_TIME_MS) {
                    log.warn("Expand scheduler timeout at page {}", currentPage);
                    break;
                }
                Pageable pageable = PageRequest.of(currentPage, PAGE_SIZE);
                Page<LeadItem> leadItemsPage = leadItemRepository
                    .findMatchEligibleItems(
                        java.util.EnumSet.of(LeadStatus.QUALIFIED, LeadStatus.UNDER_NEGOTIATION),
                        pageable);
                if (!leadItemsPage.hasContent()) {
                    break;
                }
                for (LeadItem leadItem : leadItemsPage.getContent()) {
                    try {
                        if (!leadSupplierMatchingService.shouldAutoExpand(leadItem)) {
                            totalSkipped++;
                            continue;
                        }
                        boolean neverMatched = leadItem.getLastMatchedAt() == null
                            && (leadItem.getMatchRound() == null || leadItem.getMatchRound() == 0);
                        if (neverMatched) {
                            leadSupplierMatchingService.matchLeadItemWithSuppliers(leadItem);
                        } else {
                            leadSupplierMatchingService.expandMatchForLeadItem(leadItem.getLeadItemId());
                        }
                        totalExpanded++;
                    } catch (Exception e) {
                        totalErrors++;
                        log.error("Error expanding match for lead item {}", leadItem.getLeadItemId(), e);
                    }
                }
                if (!leadItemsPage.hasNext()) {
                    break;
                }
            }
            log.info("Expand scheduler done: expanded={}, skipped={}, errors={}, duration={}ms",
                totalExpanded, totalSkipped, totalErrors, System.currentTimeMillis() - executionStart);
        } catch (Exception e) {
            log.error("Unexpected error in expand scheduler at page {}", currentPage, e);
        }
    }
}
