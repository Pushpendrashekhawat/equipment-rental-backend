package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.enums.ConditionStatus;
import com.bidforsure.tools.supplier.enums.EquipmentStatus;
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
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_equipment")
@EntityListeners(AuditingEntityListener.class)
public class SupplierEquipment implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long equipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierId", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_equipment_id", nullable = false)
    private MasterEquipment masterEquipment;

    @Column
    private Integer manufacturingYear;

    @Column(name = "attachments", length = 2000)
    private String attachments;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "currentLocationAddressId")
    private Address currentLocationAddress;

    @Column
    private Boolean isAvailable = true;

    @Column
    private Integer quantity = 1;

    @Column
    private Double baseDailyRate;

    @Column
    @Enumerated(EnumType.STRING)
    private ConditionStatus conditionStatus = ConditionStatus.GOOD;

    @Column
    @Enumerated(EnumType.STRING)
    private EquipmentStatus equipmentStatus = EquipmentStatus.AVAILABLE;

    @Column
    private Boolean isDeleted = false;

    @Column
    private Boolean isVerified = false;

    /** Admin reason when equipment is rejected / unverified (e.g. unclear photos). */
    @Column(columnDefinition = "TEXT")
    private String verificationNotes;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierEquipmentImages> images;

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

