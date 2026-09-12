package com.bidforsure.tools.lead.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Maps {@link SupplierQuoteStatus} to {@code supplier_quote_item.bid_status}.
 * Reads legacy {@code BidStatus} names ({@code QUOTED}/{@code PENDING}) so existing rows load.
 */
@Converter(autoApply = false)
public class SupplierQuoteStatusConverter implements AttributeConverter<SupplierQuoteStatus, String> {

    @Override
    public String convertToDatabaseColumn(SupplierQuoteStatus status) {
        return status == null ? null : status.name();
    }

    @Override
    public SupplierQuoteStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) {
            return null;
        }
        return switch (dbValue) {
            case "QUOTED", "SUBMITTED" -> SupplierQuoteStatus.SUBMITTED;
            case "PENDING", "DRAFT" -> SupplierQuoteStatus.DRAFT;
            default -> SupplierQuoteStatus.valueOf(dbValue);
        };
    }
}
