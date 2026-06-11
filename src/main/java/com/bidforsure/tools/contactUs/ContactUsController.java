package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("contactUs")
@AllArgsConstructor
public class ContactUsController {

    private final ContactUsService contactUsService;

    @PostMapping("new")
    public ResponseEntity<?> newQuery(@RequestBody ContactUs contactUs) {
        boolean mailSent = contactUsService.submitEnquiry(contactUs);
        if (!mailSent) {
            return ResponseModel.error(AppConstant.EMAIL_FAILED_MESSAGE);
        }
        return ResponseModel.success(AppConstant.CONTACT_SUCCESS_MESSAGE);
    }

    @PostMapping("search")
    public ResponseEntity<?> searchQuery(@RequestBody SearchRequestModel searchRequest) {
        Page<ContactUs> contactUsList = contactUsService.search(searchRequest);
        return ResponseModel.success(AppConstant.CONTACT_US_SEARCH_LIST, contactUsList);
    }

    @DeleteMapping("deleteById/{id}")
    public ResponseEntity<?> deleteContactUs(@PathVariable long id) {
        contactUsService.deleteById(id);
        return ResponseModel.deleted();
    }
}
