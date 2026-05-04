package com.bidforsure.tools.products.models;

import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.utils.Tracker;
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
public class ProductImages extends Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long productImageId;
    private ProductsImageType productsImageType;
    private String imageName;
    @JsonIgnore
    private String imageContentType;
    @JsonIgnore
    @Basic(fetch = FetchType.LAZY)
    private byte[] image;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Product product;

}
