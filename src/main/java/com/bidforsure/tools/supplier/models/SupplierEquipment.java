package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.enums.ConditionStatus;
import com.bidforsure.tools.supplier.enums.EquipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_equipment")
public class SupplierEquipment implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long equipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierId", nullable = false)
    private Supplier supplier;

    @Column(length = 100, nullable = false)
    private String subCategory;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String equipmentType;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String brand;

    @Column
    private Integer manufacturingYear;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String modelNumber;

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

    @Column(length = 500)
    private String rcDocumentUrl;

    @Column(length = 500)
    private String insuranceDocumentUrl;

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();

    @Column
    private Boolean isDeleted = false;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierEquipmentImages> images;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierEquipmentPricing> pricing;
}

