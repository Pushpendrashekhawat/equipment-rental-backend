package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.users.models.User;
import org.springframework.transaction.annotation.Transactional;

public interface SupplierLeadEnquiryService {
    String createEnquiry(Long leadItemId, User user);
    boolean isEnquiryAlreadySent(Long leadItemId, User user);
}
