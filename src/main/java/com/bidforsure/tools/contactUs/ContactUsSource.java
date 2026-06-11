package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.constant.AppConstant;

/**
 * Enquiry type stored in {@code contact_us.source_service}.
 * One table for contact us, fleet advisory, and custom sourcing leads.
 */
public enum ContactUsSource {

    CONTACT_US(
        AppConstant.CONTACT_US,
        AppConstant.CONTACT_US_TEMPLATE,
        AppConstant.CONTACT_US_SUBJECT
    ),
    FLEET_ADVISORY(
        AppConstant.FLEET_ADVISORY,
        AppConstant.FLEET_ADVISORY_TEMPLATE,
        AppConstant.FLEET_ADVISORY_SUBJECT
    ),
    CUSTOM_SOURCING(
        AppConstant.CUSTOM_SOURCING,
        AppConstant.CUSTOM_SOURCING_TEMPLATE,
        AppConstant.CUSTOM_SOURCING_SUBJECT
    );

    private final String dbValue;
    private final String mailTemplate;
    private final String subjectPrefix;

    ContactUsSource(String dbValue, String mailTemplate, String subjectPrefix) {
        this.dbValue = dbValue;
        this.mailTemplate = mailTemplate;
        this.subjectPrefix = subjectPrefix;
    }

    public String getDbValue() {
        return dbValue;
    }

    public String getMailTemplate() {
        return mailTemplate;
    }

    public String buildSubject(String fullName) {
        return subjectPrefix + fullName;
    }

    public static ContactUsSource fromDbValue(String value) {
        if (value == null || value.isBlank()) {
            return CONTACT_US;
        }
        for (ContactUsSource source : values()) {
            if (source.dbValue.equalsIgnoreCase(value.trim())) {
                return source;
            }
        }
        return CONTACT_US;
    }
}
