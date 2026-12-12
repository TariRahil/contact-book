package org.example.contactbook.dto.contact;

import org.example.contactbook.entity.PhoneNumber;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */
public record ContactResponse(
        Long id,
        String department,
        String firstName,
        String lastName,
        String email,
        String notes,
        boolean favorite,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<PhoneNumberResponse> phoneNumbers
) {
}
