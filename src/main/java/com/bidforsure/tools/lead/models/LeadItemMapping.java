package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import jakarta.persistence.*;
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
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "lead_item_mapping")
@EntityListeners(AuditingEntityListener.class)
public class LeadItemMapping implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long mappingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leadItemId", nullable = false)
    private LeadItem leadItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierEquipmentId", nullable = false)
    private SupplierEquipment supplierEquipment;

    @Column
    private Integer matchScore; // ranking score for debugging (higher = closer / better preference)

    @Column
    private Integer distanceKm; // from job site to supplier location (unused in v1; reserved for geo)

    @Column
    private Boolean isMatched = false;

    @Column
    private LocalDateTime matchedDate;

    /** Match/expand round in which this mapping was created (1-based). */
    @Column
    private Integer matchRound;

    /** Geographic ring used when this supplier was matched. */
    @Column(length = 32)
    @Enumerated(EnumType.STRING)
    private GeoRing geoRing;

    /** When the supplier was notified / mapping became visible (set on create). */
    @Column
    private LocalDateTime notifiedAt;

    @Column
    private Boolean isRead = false; // whether supplier has read the lead item mapping notification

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
