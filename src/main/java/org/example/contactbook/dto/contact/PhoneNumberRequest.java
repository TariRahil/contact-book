package org.example.contactbook.dto.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.contactbook.entity.PhoneType;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */
public record PhoneNumberRequest(

        Long id,

        @NotBlank(message = "Phone number is required.")
        @Size(max = 30)
        String phoneNumber,

        @NotNull(message = "Phone type is required.")
        PhoneType phoneType,

        boolean primary
) {}
