package com.bidforsure.tools.products.models;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(columnDefinition = "TEXT")
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String shortDescription;

    @Column(columnDefinition = "TEXT")
    private String additionalDescription;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<Variants> variants;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImages> productImages;

    @ManyToMany
    @JoinTable(name = "projectCategory",joinColumns = @JoinColumn(name = "productId"),
            inverseJoinColumns = @JoinColumn(name = "categoryId"))
    @JsonIncludeProperties({"id", "name"})
    private List<Category> categories;

    @JoinTable(name = "productSubcategory",joinColumns = @JoinColumn(name = "productId"),
            inverseJoinColumns = @JoinColumn(name = "subcategoryId"))
    @ManyToMany
    @JsonIncludeProperties({"id", "name"})
    private List<Subcategory> subcategories;

}
