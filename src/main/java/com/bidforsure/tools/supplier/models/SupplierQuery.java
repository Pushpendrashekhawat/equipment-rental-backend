package com.bidforsure.tools.supplier.models;

import com.bidforsure.tools.utils.Tracker;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class SupplierQuery extends Tracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull(message = "Full Name should not be empty")
    @NotEmpty(message = "Full Name should not be empty")
    @NotBlank(message = "Full Name should not be empty")
    private String fullName;

    @NotNull(message = "Company Name should not be empty")
    @NotEmpty(message = "Company Name should not be empty")
    @NotBlank(message = "Company Name should not be empty")
    private String companyName;

    @NotNull(message = "Contact Number should not be empty")
    @NotEmpty(message = "Contact Number should not be empty")
    @NotBlank(message = "Contact Number should not be empty")
    private String contactNumber;

//    @NotNull(message = "EmailId should not be empty")
//    @NotEmpty(message = "EmailId should not be empty")
//    @NotBlank(message = "EmailId should not be empty")
    private String emailId;

    @NotNull(message = "Equipment Type should not be empty")
    @NotEmpty(message = "EquipmentType should not be empty")
    @NotBlank(message = "EquipmentType should not be empty")
    private String equipmentType;

    @NotNull(message = "City should not be empty")
    @NotEmpty(message = "City should not be empty")
    @NotBlank(message = "City Name should not be empty")
    private String city;
}
