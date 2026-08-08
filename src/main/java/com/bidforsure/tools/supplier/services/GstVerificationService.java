package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.GstApiResponse;
import com.bidforsure.tools.supplier.dtos.GstinVerifyRequest;
import com.bidforsure.tools.supplier.dtos.GstinVerifyResponse;

public interface GstVerificationService {
    GstApiResponse verifyGst(String gstNumber);

    GstinVerifyResponse verifyGstV1(String gstNumber);
}
