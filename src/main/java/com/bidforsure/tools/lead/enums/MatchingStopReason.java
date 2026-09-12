package com.bidforsure.tools.lead.enums;

/**
 * Why automated matching was parked. Ops expand/assign can still proceed.
 */
public enum MatchingStopReason {
    /**
     * Legacy: enough supplier quotes submitted (no longer used for new parks).
     * Existing rows are cleared on refresh until a quote is accepted.
     */
    QUOTES_RECEIVED,
    /** A winning supplier quote was accepted by ops. */
    QUOTE_ACCEPTED,
    /** Search reached NATIONAL and the last pass mapped 0 new suppliers. */
    NO_SUPPLIERS_FOUND,
    /** Auto-expand round cap reached. */
    MAX_AUTO_ROUNDS,
    /** Lead marked non-qualified by ops. */
    NON_QUALIFIED
}
