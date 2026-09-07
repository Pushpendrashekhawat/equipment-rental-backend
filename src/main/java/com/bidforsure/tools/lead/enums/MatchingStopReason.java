package com.bidforsure.tools.lead.enums;

/**
 * Why automated matching was parked. Ops expand/assign can still proceed.
 */
public enum MatchingStopReason {
    /** Enough supplier quotes received. */
    QUOTES_RECEIVED,
    /** Search reached NATIONAL and the last pass mapped 0 new suppliers. */
    NO_SUPPLIERS_FOUND,
    /** Auto-expand round cap reached. */
    MAX_AUTO_ROUNDS,
    /** Lead marked non-qualified by ops. */
    NON_QUALIFIED
}
