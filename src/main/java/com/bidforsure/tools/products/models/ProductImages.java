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
public class ProductImages {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long productImageId;

    private String imageName;
    @JsonIgnore
    private String imageType;
    @JsonIgnore
    private byte[] image;

    private ProductsImageType productImageType;

    @ManyToOne
    @JoinColumn(name = "productId")
    @JsonIgnore
    private Product product;
}
