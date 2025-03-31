package com.bidforsure.tools.settings.models;

import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.utils.Tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class City extends Tracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotNull(message = "City name should not be empty")
    @NotEmpty(message = "City name should not be empty")
    @NotBlank(message = "City name should not be empty")
    private String name;

    @ManyToOne
    @JoinColumn(name = "state_id", nullable = false)
    @JsonIgnore
    private State state;

    @OneToMany(mappedBy = "city")
    @JsonIgnore
    private List<ProductPrice> productPrice;

    public City(Long id) {
        this.id = id;
    }
}
