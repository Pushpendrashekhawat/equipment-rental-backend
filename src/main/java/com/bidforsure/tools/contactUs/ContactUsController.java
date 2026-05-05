package com.bidforsure.tools.contactUs;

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

        String templateName = "contact-us-notification";
        String subject = "New Contact Us Enquiry: " + contactUs.getFullName();

        String source = contactUs.getSourceService(); // ✅ correct field

        if ("fleet_advisory".equalsIgnoreCase(source)) {
            templateName = "fleet-advisory";
            subject = "New Fleet Advisory Request: " + contactUs.getFullName();

        } else if ("custom_sourcing".equalsIgnoreCase(source)) {
            templateName = "custom-sourcing";
            subject = "New Custom Sourcing Request: " + contactUs.getFullName();
        }

        boolean mailSent = emailService.sendMail(
            emailService.getSupportEmail(),
            subject,
            templateName,
            Map.of("contactUs", contactUs, "submittedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"))),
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
