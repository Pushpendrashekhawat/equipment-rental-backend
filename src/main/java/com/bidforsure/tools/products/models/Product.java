package com.bidforsure.tools.products.models;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonRawValue;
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
    @JsonRawValue
    private String additionalDescription;


   @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,orphanRemoval = true)
   @JsonIncludeProperties({"productImageId","productsImageType"})
   private List<ProductImages> images;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,orphanRemoval = true)
    @JsonIgnoreProperties({"createdDate","modifiedDate","createdBy","modifiedBy","status"})
    @org.hibernate.annotations.SQLRestriction("is_deleted = false")
    private List<ProductPrice> prices;

    private boolean enquiry  = false;

    @ManyToMany
    @JoinTable(
        name = "product_category",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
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
