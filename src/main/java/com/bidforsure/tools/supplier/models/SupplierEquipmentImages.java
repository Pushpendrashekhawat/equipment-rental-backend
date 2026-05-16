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

    @Lob
    @Column(name = "image_data", nullable = false)
    private byte[] imageData;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "content_type")
    private String contentType;

    @Column
    @Enumerated(EnumType.STRING)
    private ImageType imageType = ImageType.OTHER;

    @Column
    private LocalDateTime uploadedDate = LocalDateTime.now();

    @Column
    private Boolean isDeleted = false;
}

