package com.bidforsure.tools.categories.models;

import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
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
public class Subcategory extends Tracker {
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

    @ManyToOne
    @JoinColumn(name = "categoryId")
    @JsonIncludeProperties({"id", "name"})
    private Category category;

    @ManyToMany(mappedBy = "subcategories")
    @JsonIgnore
    private List<Product> products;

    // Transient field - calculated at service layer, not stored in database
    // Minimum amountDaily from all products in this subcategory
    @Transient
    private Integer priceStartsFrom;

    public Subcategory(Long val) {
        this.id = val;
    }
}
