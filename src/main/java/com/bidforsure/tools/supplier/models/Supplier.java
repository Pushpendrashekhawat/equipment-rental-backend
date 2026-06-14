package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.users.models.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
@Table(name = "supplier")
@JsonIgnoreProperties({"bankDetails", "equipment"})
@EntityListeners(AuditingEntityListener.class)
public class Supplier implements Serializable {
    public static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long supplierId;

    @OneToOne
    @JoinColumn(name = "userId", unique = true, nullable = false)
    private User user;

    @Column(length = 100)
    private String businessName;

    @JoinTable(name = "supplierSubcategory",joinColumns = @JoinColumn(name = "supplierId"), inverseJoinColumns = @JoinColumn(name = "subcategoryId"))
    @ManyToMany
    @JsonIncludeProperties({"id", "name"})
    private List<Subcategory> subcategories;

    @Column
    @Enumerated(EnumType.STRING)
    private BusinessType businessType = BusinessType.INDIVIDUAL;

    @Column(unique = true, length = 20)
    private String gstNumber;

    @Column
    private Boolean gstVerified = false;

    @Column(unique = true, length = 20)
    private String panNumber;

    // Registered Address (moved to Address table)
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "registeredAddressId")
    private Address registeredAddress;

    @Column
    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String verificationNotes;

    @Column
    private Boolean isActive = true;

    @Column
    private Integer profileCompletionPercentage = 0; // 0-100

    @Column
    private Boolean isDeleted = false;

    @Column
    @Enumerated(EnumType.STRING)
    private RegistrationStep currentStep; // 1: Mobile, 2: GST, 3: Business, 4: Category, 5: Dashboard, 6: Bank Details, 7: Equipment

    @OneToOne(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SupplierBankDetails bankDetails;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SupplierEquipment> equipment;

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
