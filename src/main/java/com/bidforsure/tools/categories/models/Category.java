package com.bidforsure.tools.categories.models;

import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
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
public class Category extends Tracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)

    @Size(min = 3, max = 50, message = "Category name should contain 3-50 letters")
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String imageName;

    @JsonIgnore
    private String imageType;
    @JsonIgnore
    private byte[] image;

    @OneToMany(mappedBy = "category")
    @JsonManagedReference
    @JsonIgnore
    private Set<Subcategory> subcategories;


    public Category(long id) {
        this.id = id;
    }

    @ManyToMany(mappedBy = "categories")
    @JsonIgnore
    private List<Product> products;


}
