package com.offleet.backend.lead.contactUs;

import com.offleet.backend.common.smsGateway.EmailService;
import com.offleet.backend.common.utils.ResponseModel;
import com.offleet.backend.common.utils.SearchRequestModel;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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

        boolean mailSent = emailService.sendMail(
            emailService.getSupportEmail(),
            "New Contact Us Enquiry: " + contactUs.getFullName(),
            "contact-us-notification",
            Map.of("contactUs", contactUs, "submittedAt", LocalDateTime.now()),
            null
        );

        if (!mailSent) {
            return ResponseModel.error("Email sending failed. Please try again.");
        }
        this.contactUsService.newQuery(contactUs);

        return ResponseModel.success("Thank you for contacting us. We will get back to you shortly.");
    }

    @PostMapping("search")
    ResponseEntity<?> SearchQuery(@RequestBody SearchRequestModel searchRequest) {
        Page<ContactUs> contactUsList = this.contactUsService.search(searchRequest);
        return ResponseModel.success("ContactUs search List", contactUsList);
    }

    @DeleteMapping("deleteById/{id}")
    ResponseEntity<?> deleteContactUs(@PathVariable long id) {
        this.contactUsService.deleteById(id);
        return ResponseModel.deleted();
    }
}
