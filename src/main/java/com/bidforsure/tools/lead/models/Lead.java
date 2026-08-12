package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.enums.ShiftType;
import com.bidforsure.tools.users.models.User;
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
@Table(name = "lead")
@EntityListeners(AuditingEntityListener.class)
public class Lead implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long leadId;

    @ManyToOne
    @JoinColumn(name = "userId", nullable = false)
    private User user;

    // Lead Identification
    @Column(unique = true, length = 50, nullable = false)
    @NotBlank
    private String leadNumber; // e.g., LD-20260812-001 (daily sequence)

    @Column(length = 100)
    private String leadTitle;

    @Column(columnDefinition = "TEXT")
    private String leadDescription;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(length = 100)
    private String leadSource; // e.g., Website, Referral, Advertisement

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LeadStatus leadStatus = LeadStatus.NEW;

    @Column
    private Double estimatedRentalAmount;

    @Column
    private Double estimatedTotalGst;

    @Column
    private Double estimatedSubTotal;

    @Column
    private Double estimatedTotalAmount;

    @Column
    private Boolean isBookingAmountPaid = false;

    @Column
    private Double bookingAmount;

    @Column(length = 50) // GST level Restriction
    private String gstNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jobsiteAddressId")
    private Address jobsiteAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billingAddressId")
    private Address billingAddress;

    @Column(length = 100)
    private String projectName;

    @Column(length = 100)
    private String projectType; // Bridge, Road, Building, Mining etc.

    @Column
    @Enumerated(EnumType.STRING)
    private ShiftType shiftType;

    @Column(length = 50)
    private Double shiftHrs;

    @Column(length = 50)
    private String contractType;

    @Column
    private boolean foodIncluded = true;

    @Column
    private boolean accommodationIncluded = true;

    @Column
    private boolean operatorIncluded = true;

    @Column
    private boolean fuelIncluded = true;

    @Column
    private boolean adminCreated = false;

    @Column
    private boolean verified = false;

    @Column
    private Integer advanceRentMonths = 1;

    @Column
    private Boolean isAdvanceIncluded;

    @Column
    private Integer paymentTermDays;

    @OneToMany(mappedBy = "lead", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LeadPayment> payments;

    @OneToMany(mappedBy = "lead", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LeadItem> items;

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

