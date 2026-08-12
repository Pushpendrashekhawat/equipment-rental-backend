package com.bidforsure.tools.supplier.util;

import com.bidforsure.tools.supplier.models.Supplier;

public class SupplierUtil {
    private SupplierUtil() {
    }
    public static void setProfileCompletion(Supplier supplier) {
        if(supplier.getProfileCompletionPercentage() != null && supplier.getProfileCompletionPercentage() <= 80) {
            supplier.setProfileCompletionPercentage(supplier.getProfileCompletionPercentage() + 20);
        }
    }
}
