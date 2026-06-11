package com.bidforsure.tools.contactUs;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "contact_us")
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

    private String emailId;

    /**
     * Enquiry type: {@code contact_us}, {@code fleet_advisory}, or {@code custom_sourcing}.
     * See {@link ContactUsSource}.
     */
    @Column(name = "source_service")
    private String sourceService;

    @Column(name = "requirement", columnDefinition = "TEXT")
    @Size(max = 500, message = "Requirement text is too long")
    private String requirement;

    private String state;
}
