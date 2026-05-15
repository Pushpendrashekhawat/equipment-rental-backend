package com.bidforsure.tools.validations;


import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.constant.AppConstant;

public class CheckoutValidation {

    private CheckoutValidation() {}

    public static void validateCheckoutRequest(
        CheckoutDetails checkoutDetails
    ) {

        ValidationUtil.requireTrue(
            checkoutDetails.getCartIds() != null &&
                !checkoutDetails.getCartIds().isEmpty(),
            AppConstant.CART_ID_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getPhoneNumber(),
            AppConstant.PHONE_NUMBER_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getFirstName(),
            AppConstant.FIRST_NAME_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getJobsiteAddress(),
            AppConstant.JOBSITE_ADDRESS_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getCity(),
            AppConstant.CITY_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getState(),
            AppConstant.STATE_REQUIRED
        );

        ValidationUtil.requireNonEmpty(
            checkoutDetails.getPinCode(),
            AppConstant.PINCODE_REQUIRED
        );

        validateTaxId(
            checkoutDetails.getGstPan()
        );
    }

    public static void validateTaxId(
        String taxId
    ) {

        ValidationUtil.requireNonEmpty(
            taxId,
            AppConstant.TAX_ID_REQUIRED
        );

        String formattedTaxId =
            taxId.trim().toUpperCase();

        boolean isPan =
            formattedTaxId.matches(
                AppConstant.PAN_REGEX
            );

        boolean isGst =
            formattedTaxId.matches(
                AppConstant.GST_REGEX
            );

        ValidationUtil.requireTrue(
            isPan || isGst,
            AppConstant.INVALID_TAX_ID_FORMAT
        );
    }
}
