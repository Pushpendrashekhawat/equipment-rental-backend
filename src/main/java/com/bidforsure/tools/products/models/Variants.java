package com.bidforsure.tools.products.models;

import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "productVariants")
public class Variants extends Tracker {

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

    private long primaryImage;
    private Set<Long> secondaryImagesId;

    @OneToMany(mappedBy = "variant", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ProductPrice> prices;


    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "productId")
    @JsonIgnore
    private Product product;

    public Variants(long variantId) {
        this.variantId = variantId;
    }
}
