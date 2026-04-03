package com.offleet.backend.lead.contactUs;

import com.offleet.backend.common.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

public interface ContactUsService {
    void newQuery(ContactUs contactUs);

    Page<ContactUs> search(SearchRequestModel searchRequest);

    void deleteById(long id);
}
