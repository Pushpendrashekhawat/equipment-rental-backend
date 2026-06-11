package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
@AllArgsConstructor
@Slf4j
public class ContactUsServiceImpl implements ContactUsService {

    private static final String STATE_NOT_PROVIDED = "N/A";
    private static final DateTimeFormatter SUBMITTED_AT_FORMAT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    private final ContactUsRepo contactUsRepo;
    private final EmailService emailService;

    @Override
    @Transactional
    public boolean submitEnquiry(ContactUs contactUs) {
        prepareForPersist(contactUs);
        contactUsRepo.save(contactUs);
        return sendNotificationEmail(contactUs);
    }

    @Override
    public Page<ContactUs> search(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (!searchRequest.getKeyword().isEmpty()) {
            return contactUsRepo.findAllByFullNameContainingIgnoreCaseOrContactNumberOrEmailIdOrState(
                searchRequest.getKeyword(),
                searchRequest.getKeyword(),
                searchRequest.getKeyword(),
                searchRequest.getKeyword(),
                pageable
            );
        }
        return contactUsRepo.findAll(pageable);
    }

    @Override
    public void deleteById(long id) {
        contactUsRepo.deleteById(id);
    }

    private void prepareForPersist(ContactUs contactUs) {
        if (contactUs.getState() == null || contactUs.getState().isBlank()) {
            contactUs.setState(STATE_NOT_PROVIDED);
        }
        if (contactUs.getSourceService() == null || contactUs.getSourceService().isBlank()) {
            contactUs.setSourceService(ContactUsSource.CONTACT_US.getDbValue());
        } else {
            contactUs.setSourceService(contactUs.getSourceService().trim().toLowerCase());
        }
    }

    private boolean sendNotificationEmail(ContactUs contactUs) {
        ContactUsSource source = ContactUsSource.fromDbValue(contactUs.getSourceService());
        String submittedAt = LocalDateTime.now().format(SUBMITTED_AT_FORMAT);

        boolean sent = emailService.sendMail(
            emailService.getSupportEmail(),
            source.buildSubject(contactUs.getFullName()),
            source.getMailTemplate(),
            Map.of("contactUs", contactUs, "submittedAt", submittedAt),
            null
        );

        if (!sent) {
            log.warn(
                "Contact enquiry saved (id pending) but notification email failed for source={}, phone={}",
                source.getDbValue(),
                contactUs.getContactNumber()
            );
        }
        return sent;
    }
}
