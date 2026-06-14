package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.supplier.enums.AccountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_bank_details")
@EntityListeners(AuditingEntityListener.class)
public class SupplierBankDetails implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long bankDetailId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplierId", unique = true, nullable = false)
    private Supplier supplier;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String accountHolderName;

    @Column(length = 50, nullable = false)
    @NotBlank
    private String accountNumber;

    @Column(length = 20, nullable = false)
    @NotBlank
    private String ifscCode;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String bankName;

    @Column(length = 100)
    private String branchName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    @Column
    private Boolean isVerified = false;

    @Column
    private LocalDateTime verificationDate;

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
