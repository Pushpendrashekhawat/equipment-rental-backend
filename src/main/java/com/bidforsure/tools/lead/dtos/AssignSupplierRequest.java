package com.bidforsure.tools.lead.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignSupplierRequest {
    /** Supplier equipment to map onto the lead item (ops override, may be unverified). */
    private Long supplierEquipmentId;
}
