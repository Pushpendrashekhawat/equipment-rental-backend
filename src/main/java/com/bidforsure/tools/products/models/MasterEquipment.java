package com.bidforsure.tools.products.models;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.enums.MasterEquipmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "master_equipment",
    uniqueConstraints = @UniqueConstraint(name = "uk_master_equipment_normalized_key", columnNames = "normalized_key")
)
@EntityListeners(AuditingEntityListener.class)
public class MasterEquipment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategory_id", nullable = false)
    private Subcategory subcategory;

    @Column(length = 120, nullable = false)
    private String brand;

    @Column(length = 200, nullable = false)
    private String model;

    @Column(nullable = false)
    private Double capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CapacityUnit unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MasterEquipmentStatus status = MasterEquipmentStatus.UNVERIFIED;

    @Column(name = "normalized_key", length = 512, nullable = false)
    private String normalizedKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Builder.Default
    @Column
    private Boolean isDeleted = false;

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
