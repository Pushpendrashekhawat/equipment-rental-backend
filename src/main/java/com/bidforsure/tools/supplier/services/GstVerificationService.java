package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.GstApiResponse;

public interface GstVerificationService {
    GstApiResponse verifyGst(String gstNumber);
}
