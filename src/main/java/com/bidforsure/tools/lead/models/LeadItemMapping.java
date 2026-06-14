package com.bidforsure.tools.lead.models;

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
    private Integer matchScore; // 0-100

    @Column
    private Integer distanceKm; // from job site to supplier location

    @Column
    private Boolean isMatched = false;

    @Column
    private LocalDateTime matchedDate;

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
