package com.bidforsure.tools.products.models;

import com.bidforsure.tools.enums.ProductsImageType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class VariantImages {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long imageId;

    private String imageName;
    @JsonIgnore
    private String imageType;
    @JsonIgnore
    private byte[] image;

    private ProductsImageType productImageType;

    @ManyToOne
    @JoinColumn(name = "variantId")
    @JsonIgnore
    private Variants variants;
}
