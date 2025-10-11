package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

public interface ContactUsService {
    void newQuery(ContactUs contactUs);

    Page<ContactUs> search(SearchRequestModel searchRequest);

    void deleteById(long id);
}
