package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.BidStatus;
import com.bidforsure.tools.lead.enums.PaymentTerms;
import com.bidforsure.tools.supplier.models.Supplier;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "lead_bid")
public class LeadBid implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long bidId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leadId", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leadItemId", nullable = false)
    private LeadItem leadItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierId", nullable = false)
    private Supplier supplier;

    @Column(precision = 12, nullable = false)
    @NotNull
    private Double bidAmount;

    @Column(precision = 12)
    private Double gstAmount;

    @Column(precision = 12)
    private Double totalBidAmount;

    // Discounts & Charges
    @Column(precision = 12)
    private Double discountOffered;

    @Column(precision = 5)
    private Double discountPercentage;

    @Column(precision = 10)
    private Double deliveryCharges;

    @Column
    private Integer deliveryDays;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentTerms paymentTerms;

    @Column(precision = 5)
    private Double advancePercentage;

    @Column(precision = 12)
    private Double advanceAmount;

    @Column
    private Boolean insuranceIncluded = false;

    @Column
    private Boolean maintenanceIncluded = false;

    @Column
    private Boolean driverIncluded = false;

    @Column(columnDefinition = "TEXT")
    private String additionalNotes;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BidStatus bidStatus = BidStatus.PENDING;

    @Column
    private LocalDateTime acceptedDate;

    @Column
    private LocalDateTime expiryDate;

    @Column
    private LocalDateTime submittedDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();
}

