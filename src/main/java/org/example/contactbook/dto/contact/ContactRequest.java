package org.example.contactbook.dto.contact;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.example.contactbook.entity.PhoneNumber;

import java.util.List;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */
public record ContactRequest(

        Long id,

        @Size(max = 150)
        String department,

        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Last name is required.")
        @Size(max = 100)
        String lastName,

        @Email(message = "Email format is not valid.")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 2000)
        String notes,

        boolean favorite,

        @Valid
        List<PhoneNumberRequest> phoneNumbers
) {}
