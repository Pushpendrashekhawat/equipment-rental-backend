package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.supplier.enums.PricingType;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_equipment_pricing")
public class SupplierEquipmentPricing implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long pricingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipmentId", nullable = false)
    private SupplierEquipment equipment;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PricingType pricingType;

    @Column
    private Double rate;

    @Column
    private Integer minimumDays = 1;

    // Discount (optional)
    @Column
    private Double discountPercentage = 0.0;

    @Column
    private Double discountRate;

    // Validity
    @Column
    private Boolean isActive = true;

    @Column
    private LocalDate validFrom;

    @Column
    private LocalDate validTill;

    // Audit
    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();
}
