package com.bidforsure.tools.cartCheckout.models;

import com.bidforsure.tools.constant.AppConstant;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@ToString
public class CheckoutDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long checkoutId;
    private long userId;
    private List<Long> cartIds;
    private String duration;
    @Size(max = 20, min = 2, message = "Name should be contain minimum 3 and maximum 20 digits")
    private String firstName;
    private String lastName;
    @NotBlank(message = "phone no should not be null")
    @NotNull(message = "phone no should not be null")
    @NotEmpty(message = "phone no should not be null")

    @Pattern(regexp = AppConstant.PHONE_REGEX, message = AppConstant.INVALID_PHONE_NUMBER)
    @Size(min = 10, max = 16, message = "Phone Number should be contains 10-16 digits")
    private String phoneNumber;
    private String email;
    @Column(name = "gst_pan")
    @Pattern(regexp = AppConstant.GST_REGEX, message = AppConstant.TAX_ID_GST_INVALID)
    private String gst;
    private String jobsiteAddress;
    private String city;
    private String state;
    private String pinCode;
    private boolean diffBillAddress;
    private double rentalCharge;
    private double totalGST;
    private double subTotal;
    private boolean isPartial;
    private double partialAmount;
    private String checkoutStatus;
    private String orderId;
    private String bankReferenceId;
    private String bankPaymentLink;
    private String bankReferenceStaus;
    private String bankReferenceMessage;
    private double totalAmountPay;
    @CreationTimestamp
    private LocalDateTime createdDate;
    @Transient
    private List<Cart> cartDetails;

}
