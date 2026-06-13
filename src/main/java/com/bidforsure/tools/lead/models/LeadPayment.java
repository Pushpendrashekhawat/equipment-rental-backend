package com.bidforsure.tools.lead.models;

import com.bidforsure.tools.lead.enums.PaymentStatus;
import com.bidforsure.tools.lead.enums.PaymentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "lead_payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeadPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @Column(nullable = false)
    private Double amount;

    @Column
    @Enumerated(EnumType.STRING)
    private PaymentType paymentType; // BOOKING, ADVANCE, RENTAL, SECURITY

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 100)
    private String paymentGatewayReferenceId;

    @Column(length = 100)
    private String transactionId;

    @Column(length = 50)
    private String paymentMode; // UPI, CARD, NETBANKING

    @Column(length = 50)
    private String bankPaymentLink;

    @Column
    private LocalDateTime paymentDate;

    @Column
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column
    private LocalDateTime modifiedDate = LocalDateTime.now();

    @Column
    private String createdBy;

    @Column
    private String modifiedBy;
}
