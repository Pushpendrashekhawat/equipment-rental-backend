package com.bidforsure.tools.validations;


import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.products.models.ProductEnquiry;

public class EnquiryValidation {

    private EnquiryValidation() {
    }

    public static void validate(
        ProductEnquiry enquiry
    ) {

        ValidationUtil.requireNotNull(
            enquiry,
            AppConstant.ENQUIRY_REQUEST_REQUIRED
        );

        ValidationUtil.requireNotNull(
            enquiry.getProductId(),
            AppConstant.PRODUCT_ID_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            enquiry.getFirstName(),
            AppConstant.FIRST_NAME_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            enquiry.getPhoneNumber(),
            AppConstant.PHONE_NUMBER_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            enquiry.getCity(),
            AppConstant.CITY_REQUIRED
        );
    }
}
