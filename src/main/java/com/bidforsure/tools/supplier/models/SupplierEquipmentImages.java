package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.supplier.enums.ImageType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "supplier_equipment_images")
public class SupplierEquipmentImages implements Serializable {
    public static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long imageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipmentId", nullable = false)
    private SupplierEquipment equipment;

    @Column(length = 500, nullable = false)
    @NotBlank
    private String imageUrl;

    @Column
    @Enumerated(EnumType.STRING)
    private ImageType imageType = ImageType.OTHER;

    @Column
    private Integer displayOrder = 0;

    @Column
    private LocalDateTime uploadedDate = LocalDateTime.now();

    @Column
    private Boolean isDeleted = false;
}

