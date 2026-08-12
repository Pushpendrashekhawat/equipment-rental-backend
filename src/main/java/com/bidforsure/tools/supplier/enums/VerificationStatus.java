package com.bidforsure.tools.supplier.enums;

public enum VerificationStatus {
    /** Submitted / waiting in admin queue. */
    PENDING,
    /**
     * Admin started review and needs more from the supplier (docs, categories, corrections).
     * Not match-eligible. Prefer this over SUSPENDED for ops back-and-forth.
     */
    NEEDS_INFO,
    VERIFIED,
    REJECTED,
    /** Hard block — reserved for abuse / compliance; prefer NEEDS_INFO for incomplete onboarding. */
    SUSPENDED
}
