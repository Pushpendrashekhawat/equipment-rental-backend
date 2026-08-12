package com.bidforsure.tools.settings.models;

import com.bidforsure.tools.enums.AddressType;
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

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "address")
@EntityListeners(AuditingEntityListener.class)
public class Address implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long addressId;

    @Column(columnDefinition = "TEXT", nullable = false)
    @NotBlank
    private String addressLine;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String city;

    @Column(length = 100, nullable = false)
    @NotBlank
    private String state;

    @Column(length = 10, nullable = false)
    private String pincode;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String locationName;

    private Double latitude;

    private Double longitude;

    @Column
    @Enumerated(EnumType.STRING)
    private AddressType addressType;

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

