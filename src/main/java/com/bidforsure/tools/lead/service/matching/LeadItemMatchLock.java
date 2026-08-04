package com.bidforsure.tools.lead.service.matching;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Prevents overlapping match/expand runs for the same lead item within one JVM
 * (scheduler + ops API, or concurrent qualify/expand).
 *
 * Multi-instance deployments still need a DB unique constraint or distributed lock
 * as a safety net — this is the first line of defence without schema changes.
 */
@Component
public class LeadItemMatchLock {

    private final ConcurrentHashMap<Long, Boolean> inFlight = new ConcurrentHashMap<>();

    /** @return true if this caller acquired the lock and must {@link #unlock(Long)} in finally */
    public boolean tryLock(Long leadItemId) {
        if (leadItemId == null) {
            return false;
        }
        return inFlight.putIfAbsent(leadItemId, Boolean.TRUE) == null;
    }

    public void unlock(Long leadItemId) {
        if (leadItemId != null) {
            inFlight.remove(leadItemId);
        }
    }
}
