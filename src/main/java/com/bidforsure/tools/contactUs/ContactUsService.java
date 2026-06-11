package com.bidforsure.tools.contactUs;

import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

public interface ContactUsService {

    /**
     * Persist enquiry and send the notification email for its {@link ContactUsSource}.
     *
     * @return {@code true} if the email was sent successfully
     */
    boolean submitEnquiry(ContactUs contactUs);

    Page<ContactUs> search(SearchRequestModel searchRequest);

    void deleteById(long id);
}
