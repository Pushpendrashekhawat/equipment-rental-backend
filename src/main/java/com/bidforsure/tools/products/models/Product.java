package com.bidforsure.tools.products.models;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product extends Tracker {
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
    private Map<String,String> additionalDescription;

   @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,orphanRemoval = true)
   private List<ProductImages> images;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ProductPrice> prices;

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

    public Product(long id) {
        this.id = id;
    }
}
