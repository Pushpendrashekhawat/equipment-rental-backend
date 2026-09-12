package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.config.MatchingProperties;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.enums.MatchingStopReason;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.service.matching.LeadItemMatchLock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeadSupplierMatchingServiceTest {

    private final List<LeadItem> saved = new ArrayList<>();
    private LeadSupplierMatchingService matchingService;

    @BeforeEach
    void setUp() {
        saved.clear();
        MatchingProperties props = new MatchingProperties();
        props.setResponseTimeoutHours(2);
        props.setMaxAutoExpandRounds(5);
        props.setMinQuotesRequired(1);
        LeadItemRepository leadItemRepository = stubRepository(LeadItemRepository.class, saved);
        matchingService = new LeadSupplierMatchingService(
            null,
            null,
            null,
            leadItemRepository,
            props,
            null,
            new LeadItemMatchLock()
        );
    }

    @Test
    void parkMatchingOnQuoteAcceptedSetsStopReasonWithoutUsingQuoteVolume() {
        LeadItem item = qualifiedItem();
        matchingService.parkMatchingOnQuoteAccepted(item);

        assertTrue(item.getMatchingStopped());
        assertEquals(MatchingStopReason.QUOTE_ACCEPTED, item.getMatchingStopReason());
        assertEquals(1, saved.size());
    }

    @Test
    void submittedQuotesDoNotParkAutoExpand() {
        LeadItem item = qualifiedItem();
        item.setMatchingStopped(false);
        item.setMatchingStopReason(null);
        item.setLastMatchedAt(null);
        item.setMatchRound(1);

        assertTrue(matchingService.shouldAutoExpand(item));
        assertFalse(Boolean.TRUE.equals(item.getMatchingStopped()));
        assertNull(item.getMatchingStopReason());
    }

    @Test
    void legacyQuotesReceivedParkIsClearedAndDoesNotBlockExpand() {
        LeadItem item = qualifiedItem();
        item.setMatchingStopped(true);
        item.setMatchingStopReason(MatchingStopReason.QUOTES_RECEIVED);
        item.setLastMatchedAt(null);
        item.setMatchRound(1);

        assertTrue(matchingService.shouldAutoExpand(item));
        assertFalse(Boolean.TRUE.equals(item.getMatchingStopped()));
        assertNull(item.getMatchingStopReason());
        assertEquals(1, saved.size());
    }

    @Test
    void quoteAcceptedParkBlocksAutoExpandAndIsNotCleared() {
        LeadItem item = qualifiedItem();
        item.setMatchingStopped(true);
        item.setMatchingStopReason(MatchingStopReason.QUOTE_ACCEPTED);

        assertFalse(matchingService.shouldAutoExpand(item));
        assertTrue(item.getMatchingStopped());
        assertEquals(MatchingStopReason.QUOTE_ACCEPTED, item.getMatchingStopReason());
        assertTrue(saved.isEmpty());
    }

    @Test
    void acceptedItemStatusIsTerminalEvenWithoutStopReason() {
        LeadItem item = qualifiedItem();
        item.setItemStatus(ItemStatus.ACCEPTED);
        item.setMatchingStopped(false);

        assertFalse(matchingService.shouldAutoExpand(item));
    }

    private LeadItem qualifiedItem() {
        Lead lead = new Lead();
        lead.setLeadStatus(LeadStatus.QUALIFIED);
        LeadItem item = new LeadItem();
        item.setLeadItemId(30L);
        item.setLead(lead);
        item.setIsDeleted(false);
        item.setItemStatus(ItemStatus.QUOTED);
        return item;
    }

    @SuppressWarnings("unchecked")
    private static <T> T stubRepository(Class<T> type, List<LeadItem> saved) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
            if ("save".equals(method.getName()) && args != null && args.length == 1) {
                saved.add((LeadItem) args[0]);
                return args[0];
            }
            Class<?> rt = method.getReturnType();
            if (rt == boolean.class) {
                return false;
            }
            if (rt == int.class || rt == long.class) {
                return 0;
            }
            return null;
        });
    }
}
