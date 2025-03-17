package com.bidforsure.tools.categories.models;

import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Subcategory extends Tracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long subcategoryId;

    @Column(nullable = false)
    @Size(min = 3, max = 50, message = "Category name should contains 3-50 letters")
    private String subcategoryName;

    @Column(columnDefinition = "TEXT")
    private String subcategoryDesc;

    private String fileName;

    @JsonIgnore
    private String fileType;
    @JsonIgnore
    private byte[] file;

    @ManyToOne
    @JoinColumn(name = "categoryId")
    @JsonIncludeProperties({"categoryId","categoryName"})
    private Category category;
}
