package com.offleet.backend.lead.contactUs;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class ContactUs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull(message = "Full Name should not be empty")
    @NotEmpty(message = "Full Name should not be empty")
    @NotBlank(message = "Full Name should not be empty")
    private String fullName;

    @NotNull(message = "Contact Number should not be empty")
    @NotEmpty(message = "Contact Number should not be empty")
    @NotBlank(message = "Contact Number should not be empty")
    private String contactNumber;

    @NotNull(message = "EmailId should not be empty")
    @NotEmpty(message = "EmailId should not be empty")
    @NotBlank(message = "EmailId should not be empty")
    private String emailId;

    @NotNull(message = "State should not be empty")
    @NotEmpty(message = "State should not be empty")
    @NotBlank(message = "State Name should not be empty")
    private String state;
}
