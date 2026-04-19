package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
public class LeadItem implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long leadItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leadId", nullable = false)
    private Lead lead;

    @Column(length = 100)
    private String equipmentType;

    @Column(columnDefinition = "TEXT")
    private String equipmentDescription;

    @Column(nullable = false)
    @NotNull
    private Integer quantity = 1;

    @Column(nullable = false)
    @NotNull
    private LocalDate rentalStartDate;

    @Column(nullable = false)
    @NotNull
    private LocalDate rentalEndDate;

    @Column
    private Integer rentalDays;

    @Column
    private Double estimatedUnitRate;

    @Column
    private Double estimatedTotalRate;

    @Column(columnDefinition = "TEXT")
    private String specialRequirements;

    @Column
    @Enumerated(EnumType.STRING)
    private ItemStatus itemStatus = ItemStatus.REQUESTED;

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private Boolean isDeleted = false;

    @OneToMany(mappedBy = "leadItem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LeadItemMapping> equipmentMappings;

    @OneToMany(mappedBy = "leadItem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LeadBid> leadBids;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplierEquipmentId")
    private SupplierEquipment acceptedEquipment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "productId")
    private Product product;
}
