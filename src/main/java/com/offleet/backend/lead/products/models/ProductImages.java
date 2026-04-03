package com.offleet.backend.lead.products.models;

import com.offleet.backend.common.enums.ProductsImageType;
import com.offleet.backend.common.utils.Tracker;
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
    private byte[] image;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Product product;

}
