package com.bidforsure.tools.contactUs;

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
    private ContactUsService contactUsService;

    @PostMapping("new")
    ResponseEntity<?> newQuery(@RequestBody ContactUs contactUs) {
        this.contactUsService.newQuery(contactUs);
        return ResponseModel.success("Your details accepted, We will connect you soon");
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
