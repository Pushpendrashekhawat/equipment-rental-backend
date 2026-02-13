package com.bidforsure.tools.products.models;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
public class ProductPrice extends Tracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productPriceId;

    private int amount;

    @ManyToOne
    @JoinColumn(name = "cityId")
    @JsonIncludeProperties({"id","name"})
    private City city;

    private int amountDaily;
    private int amountWeekly;
    private int amountMonthly;

    @ManyToOne
    @JoinColumn(name = "projectId")
    @JsonIgnore
    private Product product;

    // Soft delete flag - when true, this price entry is considered deleted
    // This is separate from Tracker.status to specifically handle price deletions
    @JsonIgnore
    private boolean isDeleted = false;
}
