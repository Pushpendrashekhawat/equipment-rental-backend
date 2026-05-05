package com.bidforsure.tools.lead.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.enums.LeadType;
import com.bidforsure.tools.lead.enums.PaymentStatus;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.users.models.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "lead")
public class Lead implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long leadId;

    @ManyToOne
    @JoinColumn(name = "userId", nullable = false)
    private User user;

    // Lead Identification
    @Column(unique = true, length = 50, nullable = false)
    @NotBlank
    private String leadNumber; // e.g., LD-20260418-001

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LeadStatus leadStatus = LeadStatus.DRAFT;

    @Column
    @Enumerated(EnumType.STRING)
    private LeadType leadType = LeadType.COMPETITIVE_BIDDING;

    // Rental Period
    @Column
    private LocalDate startDate;

    @Column
    private LocalDate endDate;

    @Column
    private Integer durationDays;

    @Column(columnDefinition = "TEXT")
    private String rentalDescription;

    @Column
    private Double budget;

    @Column
    private Double rentalCharge;

    @Column
    private Double totalGst;

    @Column
    private Double subTotal;

    @Column
    private Double totalAmountPay;

    @Column
    private Boolean isPartial = false;

    @Column
    private Double partialAmount;

    @Column(length = 50)
    private String gstPan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jobsiteAddressId")
    private Address jobsiteAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billingAddressId")
    private Address billingAddress;

    @Column
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 100)
    private String orderId;

    @Column(length = 100)
    private String paymentGatewayReferenceId;

    @OneToMany(mappedBy = "lead", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LeadItem> items;

    @JsonIgnore
    @OneToMany(mappedBy = "lead", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierQuote> supplierQuotes;

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();

    @Column
    private Boolean isDeleted = false;
}

