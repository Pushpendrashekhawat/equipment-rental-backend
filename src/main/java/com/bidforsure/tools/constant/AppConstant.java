package com.bidforsure.tools.constant;

public class AppConstant {
    private AppConstant() {
    }

    public static final String TEMPLATE_ID = "697b00e0c4c28d5fa30a2666";

    public static final String OTP_GENERATED_SUCCESS = "OTP generated successfully";
    public static final String OTP_SENT_SUCCESS = "OTP sent successfully";
    public static final String OTP_VERIFIED_SUCCESS = "OTP verified successfully";
    public static final String INVALID_OR_EXPIRED_OTP = "Invalid or expired OTP";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String UNAUTHORIZED = "Unauthorized access";
    public static final String IN_CODE = "+91";


    public static final String ACCOUNT_LOCKED = "Your account has been locked, please contact the administrator";
    public static final String ACCOUNT_EXPIRED = "Your account has been suspended, please contact the administrator";
    public static final String CREDENTIALS_EXPIRED = "Your credentials have expired, please contact the administrator";
    public static final String ACCOUNT_DISABLED = "Your account has been disabled, please contact the administrator";
    public static final String INVALID_CREDENTIALS = "Invalid credentials";
    public static final String FIRST_NAME_REQUIRED = "First name is required.";

    public static final String PHONE_NUMBER_REQUIRED = "Phone number cannot be empty.";
    public static final String CART_ID_REQUIRED = "CartId should not be empty";

    public static final String JOBSITE_ADDRESS_REQUIRED = "Job site address should not be empty";

    public static final String CITY_REQUIRED = "City/Town should not be empty";

    public static final String STATE_REQUIRED = "State should not be empty";

    public static final String PINCODE_REQUIRED = "Pincode should not be empty";

    public static final String FLEET_ADVISORY = "fleet_advisory";
    public static final String CUSTOM_SOURCING = "custom_sourcing";

    // ================= TEMPLATE NAMES =================
    public static final String CONTACT_US_TEMPLATE = "contact-us-notification";
    public static final String FLEET_ADVISORY_TEMPLATE = "fleet-advisory";
    public static final String CUSTOM_SOURCING_TEMPLATE = "custom-sourcing";
    // ================= SUBJECTS =================
    public static final String CONTACT_US_SUBJECT = "New Contact Us Enquiry: ";

    public static final String FLEET_ADVISORY_SUBJECT = "New Fleet Advisory Request: ";

    public static final String CUSTOM_SOURCING_SUBJECT = "New Custom Sourcing Request: ";
    // ================= RESPONSE MESSAGES =================
    public static final String EMAIL_FAILED_MESSAGE = "Email sending failed. Please try again.";

    public static final String CONTACT_SUCCESS_MESSAGE = "Thank you for contacting us. We will get back to you shortly.";
    // Regex patterns
    public static final String PHONE_REGEX = "^[6-9]\\d{9}$"; // Indian mobile number format
    public static final String GST_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$"; // GST format
    public static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";

}
