package org.example.contactbook.dto.contact;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.example.contactbook.entity.PhoneNumber;

import java.util.List;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */
public record ContactRequest(

        Long id,

        @NotBlank(message = "First name is required")
        @Size(max = 30)
        String firstName,

        @NotBlank(message = "Last name is required.")
        @Size(max = 30)
        String lastName,

        @NotBlank(message = "Email is required.")
        @Size(max = 255)
        String email,

        @Size(max = 2000)
        String notes,

        boolean favorite,

        @Valid
        List<PhoneNumberRequest> phoneNumbers
) {}
