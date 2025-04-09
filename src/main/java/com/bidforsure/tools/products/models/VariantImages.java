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
@Table(name = "productVariantImages")
public class VariantImages extends Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long imageId;

    private String imageName;
    @JsonIgnore
    private String imageType;
    @JsonIgnore
    private byte[] image;
}
