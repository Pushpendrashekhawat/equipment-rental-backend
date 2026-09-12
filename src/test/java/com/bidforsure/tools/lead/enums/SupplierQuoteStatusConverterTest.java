package com.bidforsure.tools.lead.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SupplierQuoteStatusConverterTest {

    private final SupplierQuoteStatusConverter converter = new SupplierQuoteStatusConverter();

    @Test
    void writesCanonicalSupplierQuoteStatusNames() {
        assertEquals("SUBMITTED", converter.convertToDatabaseColumn(SupplierQuoteStatus.SUBMITTED));
        assertEquals("DRAFT", converter.convertToDatabaseColumn(SupplierQuoteStatus.DRAFT));
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void readsLegacyBidStatusNames() {
        assertEquals(SupplierQuoteStatus.SUBMITTED, converter.convertToEntityAttribute("QUOTED"));
        assertEquals(SupplierQuoteStatus.SUBMITTED, converter.convertToEntityAttribute("SUBMITTED"));
        assertEquals(SupplierQuoteStatus.DRAFT, converter.convertToEntityAttribute("PENDING"));
        assertEquals(SupplierQuoteStatus.DRAFT, converter.convertToEntityAttribute("DRAFT"));
        assertEquals(SupplierQuoteStatus.ACCEPTED, converter.convertToEntityAttribute("ACCEPTED"));
        assertEquals(SupplierQuoteStatus.REJECTED, converter.convertToEntityAttribute("REJECTED"));
    }
}
