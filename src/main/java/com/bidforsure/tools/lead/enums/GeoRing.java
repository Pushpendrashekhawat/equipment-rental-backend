package com.bidforsure.tools.lead.enums;

/**
 * Progressive geographic expansion rings for supplier matching (closest → farthest).
 */
public enum GeoRing {
    PINCODE,
    CITY,
    STATE,
    BORDER_STATES,
    NATIONAL;

    public GeoRing next() {
        int nextOrdinal = ordinal() + 1;
        if (nextOrdinal >= values().length) {
            return this;
        }
        return values()[nextOrdinal];
    }

    public boolean isAtOrBeyond(GeoRing other) {
        return ordinal() >= other.ordinal();
    }
}
