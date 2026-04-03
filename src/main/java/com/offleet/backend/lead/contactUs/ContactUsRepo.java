package com.offleet.backend.lead.contactUs;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactUsRepo extends JpaRepository<ContactUs, Long> {
    Page<ContactUs> findAllByFullNameContainingIgnoreCaseOrContactNumberOrEmailIdOrState(String fullName, String contactNumber, String email, String state, Pageable pageable);
}
