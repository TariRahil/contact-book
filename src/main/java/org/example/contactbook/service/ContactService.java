package org.example.contactbook.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.example.contactbook.dto.contact.ContactRequest;
import org.example.contactbook.dto.contact.ContactResponse;
import org.example.contactbook.dto.contact.PhoneNumberRequest;
import org.example.contactbook.entity.Contact;
import org.example.contactbook.entity.PhoneNumber;
import org.example.contactbook.exception.ContactNotFoundException;
import org.example.contactbook.exception.InvalidPhoneNumberException;
import org.example.contactbook.exception.MultiplePrimaryPhoneNumberException;
import org.example.contactbook.mapper.ContactMapper;
import org.example.contactbook.repository.ContactRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.util.*;

/**
 * Added by r.tari, contact-book, 11/22/2026
 */
@Service
@Transactional
public class ContactService {
    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;
    private final Validator validator;

    public ContactService(ContactRepository contactRepository,
                          ContactMapper contactMapper,
                          Validator validator) {
        this.contactRepository = contactRepository;
        this.contactMapper = contactMapper;
        this.validator = validator;
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        validatePrimaryPhoneNumber(request);

        Contact contact = contactMapper.toEntity(request);

        Contact savedContact = contactRepository.save(contact);

        return contactMapper.toResponse(savedContact);
    }

    @Transactional(readOnly = true)
    public ContactResponse findById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() ->
                        new ContactNotFoundException(id));

        return contactMapper.toResponse(contact);
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> findAll() {
        return contactRepository.findAll()
                .stream()
                .map(contactMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteById(Long id) {
        Contact contact = contactRepository.findById(id)
                        .orElseThrow(() -> new ContactNotFoundException(id));
        contactRepository.delete(contact);
    }

    @Transactional
    public ContactResponse update(Long id, ContactRequest request) {

        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        validatePrimaryPhoneNumber(request);

        contact.update(request);

        // Keep track of existing phone numbers
        Map<Long, PhoneNumber> existingPhoneNumber = new HashMap<>();
        for (PhoneNumber phoneNumber : contact.getPhoneNumbers())
            existingPhoneNumber.put(phoneNumber.getId(), phoneNumber);

        Set<Long> retainedPhoneNumberIds = new HashSet<>();

        if (request.phoneNumbers() != null) {
            for (PhoneNumberRequest phoneNumberRequest : request.phoneNumbers()) {
                PhoneNumber newPhoneNumber;

                if (phoneNumberRequest.id() == null) {

                    // New phone number
                    newPhoneNumber = PhoneNumber.create(phoneNumberRequest);
                    contact.addPhoneNumber(newPhoneNumber);
                } else {

                        newPhoneNumber = existingPhoneNumber.get(phoneNumberRequest.id());

                    if (newPhoneNumber == null) {
                        throw new InvalidPhoneNumberException(phoneNumberRequest.id());
                    }

                    if (!retainedPhoneNumberIds.add(newPhoneNumber.getId())) {
                        throw new InvalidPhoneNumberException(phoneNumberRequest.id());
                    }
                }
                newPhoneNumber.setPhoneNumber(phoneNumberRequest.phoneNumber());
                newPhoneNumber.setPhoneType(phoneNumberRequest.phoneType());
                newPhoneNumber.setPrimary(phoneNumberRequest.primary());
            }
        }

        // Remove phone numbers not included in the request
        contact.getPhoneNumbers().removeIf(newPhoneNumber -> newPhoneNumber.getId() != null
                                                && !retainedPhoneNumberIds.contains(newPhoneNumber.getId()));

        return contactMapper.toResponse(contactRepository.save(contact));
    }

    @Transactional
    public ContactResponse partialUpdate(Long id, JsonNode changes) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        if (changes == null || !changes.isObject() || changes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patch body must be a non-empty JSON object"
            );
        }

        // Reject unsupported fields
        changes.properties().forEach(property -> {
            String field = property.getKey();
            if (!List.of(
                    "department",
                    "firstName",
                    "lastName",
                    "email",
                    "notes",
                    "favorite")
                    .contains(field)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unsupported field: "  + field
                );
            }
        });

        if (changes.has("department")) {
            contact.updateDepartment(getOptionalString(changes, "department", 150));
        }

        if (changes.has("firstName")) {
            contact.updateFirstName(getRequiredString(changes, "firstName", 100));
        }

        if (changes.has("lastName")) {
            contact.updateLastName(getRequiredString(changes, "lastName", 100));
        }

        if (changes.has("email")) {
            String email = getRequiredString(changes, "email", 255);
//            validateEmail(email);
            contact.updateEmail(email);
        }

        if (changes.has("notes")) {
            contact.updateNotes(getOptionalString(changes, "notes", 2000));
        }

        if (changes.has("favorite")) {
            JsonNode value =  changes.get("favorite");

            if (!value.isBoolean()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Favorite must be a boolean."
                );
            }

            contact.updateFavorite(value.booleanValue());
        }

        return contactMapper.toResponse(contactRepository.save(contact));
    }

    private String getOptionalString(JsonNode changes, String field, int maxLength) {
        JsonNode value = changes.get(field);

        if (value.isNull())
            return null;

        if (!value.isString()
            || value.stringValue().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid value for: "  + field
            );
        }

        return value.stringValue();
    }

    private String getRequiredString(JsonNode changes, String field, int maxLength) {
        JsonNode value = changes.get(field);
        if (value == null
                || !value.isString()
                || value.stringValue().isBlank()
                || value.stringValue().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid value for  "  + field
            );
        }

        return value.stringValue();
    }

    private record EmailValue(
            @Email(message = "Email format is not valid.")
            @Size(max = 255, message = "Email must not exceed 255 characters")
            String value
    ) {}

    private void validateEmail(String email) {
        Set<ConstraintViolation<EmailValue>> validationErrors = validator.validate(new EmailValue(email));

        if (!validationErrors.isEmpty()) {
            String message = validationErrors.iterator()
                    .next()
                    .getMessage();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    message
            );
        }
    }

    private void validatePrimaryPhoneNumber(ContactRequest request) {
        if (request.phoneNumbers() == null || request.phoneNumbers().isEmpty()) {
            return;
        }

        long primaryPhoneNumberCount = request.phoneNumbers().stream()
                .filter(PhoneNumberRequest::primary)
                .count();

        if (primaryPhoneNumberCount > 1) {
            throw new MultiplePrimaryPhoneNumberException();
        }
    }
}
