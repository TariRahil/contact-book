package org.example.contactbook.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Added by r.tari, contact-book, 11/22/2026
 */
@Service
public class ContactService {
    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;

    public ContactService(ContactRepository contactRepository, ContactMapper contactMapper) {
        this.contactRepository = contactRepository;
        this.contactMapper = contactMapper;
    }

    public ContactResponse save(ContactRequest request) {
        validatePrimaryPhoneNumber(request);

        Contact contact = contactMapper.toEntity(request);

        Contact savedContact = contactRepository.save(contact);

        return contactMapper.toResponse(savedContact);
    }

    @Transactional
    public ContactResponse findById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() ->
                        new ContactNotFoundException(id));

        return contactMapper.toResponse(contact);
    }

    @Transactional
    public List<ContactResponse> findAll() {
        return contactRepository.findAll()
                .stream()
                .map(contactMapper::toResponse)
                .toList();
    }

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

        contact.setFirstName(request.firstName());
        contact.setLastName(request.lastName());
        contact.setEmail(request.email());
        contact.setFavorite(request.favorite());
        contact.setNotes(request.notes());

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
