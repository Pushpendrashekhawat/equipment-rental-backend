package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.MatchingStopReason;
import com.bidforsure.tools.lead.enums.TenureUnit;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.supplier.enums.RentalUnit;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "lead_item")
@EntityListeners(AuditingEntityListener.class)
public class LeadItem implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long leadItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leadId", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_equipment_id")
    private MasterEquipment masterEquipment; // mapped when exact brand+model is requested

    @Column(nullable = false)
    @NotNull
    private Integer quantity = 1;

    @Column
    private LocalDate rentalStartDate;

    @Column
    private LocalDate rentalEndDate;

    @Column
    private Integer tenureValue;

    @Column
    @Enumerated(EnumType.STRING)
    private TenureUnit tenureUnit;

    @Column
    private Integer rentalDays;

    @Column
    @Enumerated(EnumType.STRING)
    private RentalUnit rentalUnit;

    @Column
    private Double rentalUnitRate; // client incoming rate per unit (e.g., per day/week/month)

    @Column
    private Double estimatedUnitRate; // Offleet.com total estimated unit rate based on total duration

    @Column
    private Double estimatedTotalRate; // Offleet.com total estimated unit rate based on total duration

    /** Optional renter preference: brand (e.g. Hyundai). */
    @Column(length = 120)
    private String preferredBrand;

    /** Optional renter preference: model (e.g. 210). */
    @Column(length = 200)
    private String preferredModel;

    /**
     * Optional renter preference for manufacturing year.
     * Supports {@code 2020}, {@code 2020+}, or {@code 2018-2022}.
     * Used for ranking only (never a hard match gate).
     */
    @Column(length = 32)
    private String preferredYear;

    /**
     * Optional exact capacity demand. Null = use Product min/max band for matching.
     */
    @Column
    private Double exactCapacity;

    @Column
    @Enumerated(EnumType.STRING)
    private CapacityUnit exactCapacityUnit;

    @Column
    @Enumerated(EnumType.STRING)
    private ItemStatus itemStatus = ItemStatus.REQUESTED;

    @Column
    private Boolean isDeleted = false;

    /** Number of completed match/expand rounds (0 = never matched). */
    @Column
    private Integer matchRound = 0;

    /** Farthest geographic ring opened for this lead item so far. */
    @Column(length = 32)
    @Enumerated(EnumType.STRING)
    private GeoRing currentGeoRing;

    /** Timestamp of the last match/expand batch. */
    @Column
    private LocalDateTime lastMatchedAt;

    /** When true, brand/model preference is dropped for subsequent expands. */
    @Column
    private Boolean brandPreferenceRelaxed = false;

    /** When true, auto-expansion stops (quotes, exhausted search, round cap, or ops closed). */
    @Column
    private Boolean matchingStopped = false;

    /** Why {@link #matchingStopped} is true. Null while auto-matching is still active. */
    @Column(length = 32)
    @Enumerated(EnumType.STRING)
    private MatchingStopReason matchingStopReason;

    @OneToMany(mappedBy = "leadItem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LeadItemMapping> equipmentMappings;

    @OneToMany(mappedBy = "leadItem", fetch = FetchType.LAZY)
    private List<SupplierQuoteItem> supplierQuoteItems;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierEquipmentId")
    private SupplierEquipment acceptedEquipment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "productId", nullable = false)
    @NotNull(message = "product is required for range-based demand mapping")
    private Product product;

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

//    @AssertTrue(message = "Lead item must include product; masterEquipment is optional")
//    private boolean isDemandReferenceValid() {
//        return product != null;
//    }
}
