package com.bidforsure.tools.cartCheckout.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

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
    //    @NotBlank(message = "Name should not be empty")
//    @NotEmpty(message = "Name should not be empty")
//    @NotNull(message = "Name should not be empty")
    @Size(max = 20, min = 2, message = "Name should be contain minimum 3 and maximum 20 digits")
    private String firstName;
    private String lastName;
    @NotBlank(message = "phone no should not be null")
    @NotNull(message = "phone no should not be null")
    @NotEmpty(message = "phone no should not be null")
    @Size(min = 10, max = 16, message = "Phone Number should be contains 10-16 digits")
    private String phoneNumber;
    private String email;
    private String gstPan;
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
    @Transient
    private List<Cart> cartDetails;

}
