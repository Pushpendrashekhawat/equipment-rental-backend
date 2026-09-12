package com.bidforsure.tools.lead.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configurable knobs for supplier lead matching.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.matching")
public class MatchingProperties {

    /** Max new supplier mappings created in a single match/expand round. */
    private int maxMatchedSupplierCount = 10;

    /** Submitted-quote count is informational only; receiving quotes never parks auto-match. */
    private int minQuotesRequired = 1;

    /** Hours to wait after a match round before auto-expanding. */
    private long responseTimeoutHours = 2;

    /** Only VERIFIED suppliers participate in automated matching. */
    private boolean verifiedSuppliersOnly = true;

    /**
     * When true, only equipment with isVerified=true participates in automated matching.
     * Only relevant for suppliers that already pass the verified-supplier filter —
     * unverified suppliers are excluded earlier when {@link #verifiedSuppliersOnly} is true.
     * Default false until ops routinely verifies equipment units.
     */
    private boolean verifiedEquipmentOnly = false;

    /**
     * When false, availability flags are soft preferences (ops reality: availability often stale).
     * When true, only isAvailable=true equipment is considered.
     */
    private boolean requireLiveAvailability = false;

    /**
     * Match round from which suppliers with quantity &lt; lead quantity are also eligible.
     * Round 1 always prefers (and hard-requires) qty &gt;= lead qty; from this round onward
     * partial-qty suppliers are allowed but still ranked below full-qty ones.
     */
    private int relaxQuantityFromRound = 2;

    /**
     * Match round from which exact brand/model preference is relaxed to the product capacity range.
     * Round 1 hard-requires preferred master/brand/model when set; from this round onward
     * other equipment in the capacity range is allowed but exact matches still rank first.
     */
    private int relaxBrandFromRound = 2;

    /**
     * Max automated match/expand rounds (including empty passes). Scheduler parks
     * the item for ops when {@code matchRound} reaches this cap. Ops expand is not capped.
     */
    private int maxAutoExpandRounds = 5;

    /** Path to JSON rules for border states, density bias, capacity equivalence. */
    private String rulesResource = "classpath:matching-rules.json";
}
