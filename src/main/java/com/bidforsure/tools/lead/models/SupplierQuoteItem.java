package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.BidStatus;
import com.bidforsure.tools.lead.enums.PaymentTerms;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Per–lead-line pricing and terms from a supplier (replaces legacy {@code LeadBid}).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "supplier_quote_item")
public class SupplierQuoteItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long supplierQuoteItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_quote_id", nullable = false)
    private SupplierQuote supplierQuote;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_item_id", nullable = false)
    private LeadItem leadItem;

    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private Integer quantity = 1;

    @Column(precision = 14, nullable = false)
    @NotNull
    private Double unitRate;

    @Column(precision = 14)
    private Double lineSubtotal;

    @Column(precision = 14)
    private Double gstAmount;

    @Column(precision = 14)
    private Double lineTotal;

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
    @Builder.Default
    private PaymentTerms paymentTerms = PaymentTerms.ADVANCE;

    @Column(precision = 5)
    private Double advancePercentage;

    @Column(precision = 12)
    private Double advanceAmount;

    @Column
    @Builder.Default
    private Boolean insuranceIncluded = false;

    @Column
    @Builder.Default
    private Boolean maintenanceIncluded = false;

    @Column
    @Builder.Default
    private Boolean driverIncluded = false;

    @Column(columnDefinition = "TEXT")
    private String additionalNotes;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private BidStatus bidStatus = BidStatus.PENDING;

    @Column
    private LocalDateTime acceptedDate;

    @Column
    private LocalDateTime expiryDate;

    @Column
    @Builder.Default
    private LocalDateTime submittedDate = LocalDateTime.now();

    @Column
    @Builder.Default
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    @Builder.Default
    private LocalDateTime modifiedDate = LocalDateTime.now();
}
