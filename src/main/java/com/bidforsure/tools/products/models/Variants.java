package com.bidforsure.tools.products.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Variants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long variantId;

    @Column(columnDefinition = "TEXT")
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(columnDefinition = "TEXT")
    private String shortDescription;
    @Column(columnDefinition = "TEXT")
    private String additionalSpecs;

    private int generalPrice;

    @OneToMany(mappedBy = "variants", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VariantImages> variantsImages;

    @OneToMany(mappedBy = "variant", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ProductPrice> prices;


    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "productId")
    @JsonIgnore
    private Product product;

}
