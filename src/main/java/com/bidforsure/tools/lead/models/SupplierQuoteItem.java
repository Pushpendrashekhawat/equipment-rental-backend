package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.lead.enums.SupplierQuoteStatusConverter;
import com.bidforsure.tools.lead.enums.PaymentTerms;
import com.bidforsure.tools.supplier.models.Supplier;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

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
@EntityListeners(AuditingEntityListener.class)
public class SupplierQuoteItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long supplierQuoteItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_item_id", nullable = false)
    private LeadItem leadItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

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
    private Boolean insuranceIncluded = true;

    @Column
    @Builder.Default
    private Boolean maintenanceIncluded = true;

    @Column
    @Builder.Default
    private Boolean driverIncluded = true;

    @Column(columnDefinition = "TEXT")
    private String additionalNotes;

    @Column(name = "bid_status", nullable = false)
    @Convert(converter = SupplierQuoteStatusConverter.class)
    @Builder.Default
    private SupplierQuoteStatus quoteStatus = SupplierQuoteStatus.DRAFT;

    @Column
    private LocalDateTime acceptedDate;

    @Column
    private LocalDateTime expiryDate;

    @Column
    @Builder.Default
    private LocalDateTime submittedDate = LocalDateTime.now();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    private LocalDateTime modifiedDate;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String createdBy;

    @LastModifiedBy
    private String modifiedBy;
}
