package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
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

        boolean mailSent = emailService.sendMail("New Contact Us Enquiry " + contactUs.getFullName() + " " + contactUs.getContactNumber(), "contact-us-notification", Map.of("contactUs", contactUs, "submittedAt", LocalDateTime.now()), contactUs.getEmailId());


        if (!mailSent) {
            return ResponseModel.error("Email sending failed. Please try again.");
        }

        // Save only if mail successful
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
