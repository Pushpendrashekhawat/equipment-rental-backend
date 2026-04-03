package com.offleet.backend.lead.contactUs;

import com.offleet.backend.common.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ContactUsServiceImpl implements ContactUsService{
    private ContactUsRepo contactUsRepo;
    @Override
    public void newQuery(ContactUs contactUs) {
        this.contactUsRepo.save(contactUs);
    }

    @Override
    public Page<ContactUs> search(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (!searchRequest.getKeyword().isEmpty())
            return this.contactUsRepo.findAllByFullNameContainingIgnoreCaseOrContactNumberOrEmailIdOrState(searchRequest.getKeyword(),searchRequest.getKeyword(),searchRequest.getKeyword(),searchRequest.getKeyword(),pageable);
        return this.contactUsRepo.findAll(pageable);
    }

    @Override
    public void deleteById(long id) {
        this.contactUsRepo.deleteById(id);
    }
}
