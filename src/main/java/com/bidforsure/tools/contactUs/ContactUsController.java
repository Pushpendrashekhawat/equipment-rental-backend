package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("contactUs")
public class ContactUsController {
    private ContactUsService contactUsService;
    private EmailService emailService;


    public ContactUsController(ContactUsService contactUsService, EmailService emailService) {
        this.contactUsService = contactUsService;
        this.emailService = emailService;
    }

    @PostMapping("new")
    public ResponseEntity<?> newQuery(@RequestBody ContactUs contactUs) {

        String templateName = AppConstant.CONTACT_US_TEMPLATE;
        String subject = AppConstant.CONTACT_US_SUBJECT + contactUs.getFullName();
        String source = contactUs.getSourceService();
        if (AppConstant.FLEET_ADVISORY.equalsIgnoreCase(source)) {
            templateName = AppConstant.FLEET_ADVISORY_TEMPLATE;
            subject = AppConstant.FLEET_ADVISORY_SUBJECT + contactUs.getFullName();
        } else if (AppConstant.CUSTOM_SOURCING.equalsIgnoreCase(source)) {
            templateName = AppConstant.CUSTOM_SOURCING_TEMPLATE;
            subject = AppConstant.CUSTOM_SOURCING_SUBJECT + contactUs.getFullName();
        }
        boolean mailSent = emailService.sendMail(emailService.getSupportEmail(), subject, templateName, Map.of("contactUs", contactUs, "submittedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"))), null);
        if (!mailSent) {
            return ResponseModel.error(AppConstant.EMAIL_FAILED_MESSAGE);
        }
        this.contactUsService.newQuery(contactUs);
        return ResponseModel.success(AppConstant.CONTACT_SUCCESS_MESSAGE);
    }

    @PostMapping("search")
    ResponseEntity<?> SearchQuery(@RequestBody SearchRequestModel searchRequest) {
        Page<ContactUs> contactUsList = this.contactUsService.search(searchRequest);
        return ResponseModel.success(AppConstant.CONTACT_US_SEARCH_LIST, contactUsList);
    }

    @DeleteMapping("deleteById/{id}")
    ResponseEntity<?> deleteContactUs(@PathVariable long id) {
        this.contactUsService.deleteById(id);
        return ResponseModel.deleted();
    }
}
