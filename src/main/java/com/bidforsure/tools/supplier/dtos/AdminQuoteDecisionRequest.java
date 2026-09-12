package com.bidforsure.tools.supplier.dtos;

import lombok.Getter;
import lombok.Setter;

/**
 * Optional body for admin quote accept/reject.
 * {@code supplierEquipmentId} lets ops pin accepted equipment when multiple mappings exist.
 * {@code notes} is recorded for reject (optional).
 */
@Getter
@Setter
public class AdminQuoteDecisionRequest {
    private Long supplierEquipmentId;
    private String notes;
}
