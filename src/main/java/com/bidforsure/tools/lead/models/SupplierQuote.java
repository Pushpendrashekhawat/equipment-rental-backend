package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.supplier.models.Supplier;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "supplier_quote")
public class SupplierQuote implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long supplierQuoteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(unique = true, length = 64)
    private String quoteNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SupplierQuoteStatus quoteStatus = SupplierQuoteStatus.DRAFT;

    @Column(precision = 14)
    private Double quoteTotal;

    @Column(precision = 14)
    private Double quoteGstTotal;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column
    private LocalDateTime submittedDate;

    @Column
    private LocalDateTime expiryDate;

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();

    @OneToMany(mappedBy = "supplierQuote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierQuoteItem> items;
}
