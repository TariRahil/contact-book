package org.example.contactbook.service;

import org.example.contactbook.dto.contact.ContactRequest;
import org.example.contactbook.dto.contact.ContactResponse;
import org.example.contactbook.entity.Contact;
import org.example.contactbook.entity.PhoneNumber;
import org.example.contactbook.exception.ContactNotFoundException;
import org.example.contactbook.mapper.ContactMapper;
import org.example.contactbook.repository.ContactRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ConcurrentModificationException;
import java.util.List;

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

        contact.setFirstName(request.firstName());
        contact.setLastName(request.lastName());
        contact.setEmail(request.email());
        contact.setFavorite(request.favorite());
        contact.setNotes(request.notes());

        contact.getPhoneNumbers().clear();

        if (request.phoneNumbers() != null) {
            request.phoneNumbers().forEach(phoneRequest -> {
                PhoneNumber phoneNumber = PhoneNumber.create(phoneRequest);
                contact.addPhoneNumber(phoneNumber);
            });
        }

        Contact updatedContact = contactRepository.save(contact);
        return contactMapper.toResponse(updatedContact);
    }
}
