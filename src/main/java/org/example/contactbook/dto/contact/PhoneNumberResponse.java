package org.example.contactbook.dto.contact;

import org.example.contactbook.entity.PhoneType;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */
public record PhoneNumberResponse(
        Long id,
        String phoneNumber,
        PhoneType phoneType,
        boolean primary
) {}
