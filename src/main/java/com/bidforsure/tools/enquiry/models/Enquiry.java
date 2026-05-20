package com.bidforsure.tools.enquiry.models;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.Tracker;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "enquiry")
public class Enquiry extends Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotBlank(message = AppConstant.NAME)
    @Column(nullable = false, length = 25)
    private String name;

    @NotBlank(message = AppConstant.PHONE_NUMBER_REQUIRED)
    @Pattern(regexp = AppConstant.PHONE_REGEX, message = AppConstant.INVALID_PHONE_NUMBER)
    private String phoneNumber;

    @NotNull(message = AppConstant.CITY_REQUIRED)
    private String city;

    private String email;
    private String rentalPeriod;
}
