package org.example.contactbook.mapper;

import org.example.contactbook.dto.contact.ContactRequest;
import org.example.contactbook.dto.contact.ContactResponse;
import org.example.contactbook.dto.contact.PhoneNumberRequest;
import org.example.contactbook.dto.contact.PhoneNumberResponse;
import org.example.contactbook.entity.Contact;
import org.example.contactbook.entity.PhoneNumber;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Added by r.tari, contact-book, 11/23/2026
 */

@Component
public class ContactMapper {
    // contactRequest -> entity
    public Contact toEntity(ContactRequest request) {
        Contact contact = Contact.create(request);

        if (request.phoneNumbers() != null) {
            for (PhoneNumberRequest phoneNumberRequest : request.phoneNumbers()) {
                PhoneNumber phoneNumber = PhoneNumber.create(phoneNumberRequest);

                contact.addPhoneNumber(phoneNumber);
            }
        }

        return contact;
    }

    // entity -> contactResponse
    public ContactResponse toResponse(Contact contact) {
        List<PhoneNumberResponse> phoneNumbers =
                contact.getPhoneNumbers()
                        .stream()
                        .map(this::toPhoneNumberResponse)
                        .toList();

        return new ContactResponse(
                contact.getId(),
                contact.getDepartment(),
                contact.getFirstName(),
                contact.getLastName(),
                contact.getEmail(),
                contact.getNotes(),
                contact.getFavorite(),
                contact.getCreatedAt(),
                contact.getUpdatedAt(),
                phoneNumbers
        );
    }

    private PhoneNumberResponse toPhoneNumberResponse(PhoneNumber phoneNumber) {
        return new PhoneNumberResponse(
                phoneNumber.getId(),
                phoneNumber.getPhoneNumber(),
                phoneNumber.getPhoneType(),
                phoneNumber.isPrimary()
        );
    }
}
