package com.bidforsure.tools.lead.service;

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
 * scheduler service for lead-supplier matching.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierMatchingSchedulerService {

    private final LeadItemRepository leadItemRepository;
    private final LeadSupplierMatchingService leadSupplierMatchingService;

    private static final int PAGE_SIZE = 50;
    private static final long MAX_EXECUTION_TIME_MS = 20 * 60 * 1000; // 20 minutes safety timeout

    /**
     * Fixed rate: 3,600,000 ms = 1 hr (runs every hour)
     * Initial delay: 60000 ms = 1 minute (waits before first execution)
     */
    @Scheduled(fixedRate = 3600000, initialDelay = 60000)
    public void scheduleLeadSupplierMatching() {
        long executionStart = System.currentTimeMillis();
        log.info("Scheduled lead-supplier matching task started");

        int totalProcessed = 0;
        int totalErrors = 0;
        int currentPage = 0;

        try {
            for (currentPage = 0; currentPage < Integer.MAX_VALUE; currentPage++) {
                if (System.currentTimeMillis() - executionStart > MAX_EXECUTION_TIME_MS) {
                    log.warn("Execution timeout reached at page {}. Stopping to prevent overrun.", currentPage);
                    break;
                }
                Pageable pageable = PageRequest.of(currentPage, PAGE_SIZE);
                Page<LeadItem> leadItemsPage = leadItemRepository.findByIsDeletedFalseAndLeadLeadStatusAndLeadIsDeletedFalseOrderByCreatedDateDesc(LeadStatus.QUALIFIED, pageable);
                if (!leadItemsPage.hasContent()) {
                    log.info("All lead items processed. Total pages: {}", currentPage);
                    break;
                }
                for (LeadItem leadItem : leadItemsPage.getContent()) {
                    try {
                        // Trigger async matching for this lead item
                        leadSupplierMatchingService.matchLeadItemWithSuppliers(leadItem);
                        totalProcessed++;
                    } catch (Exception e) {
                        totalErrors++;
                        log.error("Error processing lead item {}", leadItem.getLeadItemId(), e);
                    }
                }
                log.debug("Processed page {}: {} items", currentPage, leadItemsPage.getNumberOfElements());
                if (!leadItemsPage.hasNext()) {
                    break;
                }
            }
            long executionTime = System.currentTimeMillis() - executionStart;
            log.info("Matching task completed: processed={}, errors={}, duration={}ms", totalProcessed, totalErrors, executionTime);

        } catch (Exception e) {
            log.error("Unexpected error in scheduled matching task at page {}", currentPage, e);
        }
    }
}
