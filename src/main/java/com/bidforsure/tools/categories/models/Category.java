package com.bidforsure.tools.categories.models;

import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Category extends Tracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long categoryId;

    @Column(nullable = false)
    @Size(min = 3, max = 50, message = "Category name should contains 3-50 letters")
    private String categoryName;

    @Column(columnDefinition = "TEXT")
    private String categoryDesc;

    private String fileName;

    @JsonIgnore
    private String fileType;
    @JsonIgnore
    private byte[] file;

    @OneToMany(mappedBy = "category")
    @JsonManagedReference
    private Set<Subcategory> subcategories;

    public Category(long categoryId) {
        this.categoryId = categoryId;
    }
}
