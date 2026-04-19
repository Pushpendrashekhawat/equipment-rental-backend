package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.supplier.enums.AccountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_bank_details")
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

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();
}
