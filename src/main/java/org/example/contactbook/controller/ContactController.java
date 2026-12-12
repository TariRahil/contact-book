package org.example.contactbook.controller;

import jakarta.validation.Valid;
import org.example.contactbook.dto.contact.ContactRequest;
import org.example.contactbook.dto.contact.ContactResponse;
import org.example.contactbook.service.ContactService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * Added by r.tari, contact-book, 11/24/2026
 */

@RestController
@RequestMapping("/api/contact")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse create(
            @Valid @RequestBody ContactRequest request) {
        return contactService.create(request);
    }

    @GetMapping
    public List<ContactResponse> findAll() {
        return contactService.findAll();
    }

    @GetMapping("/{id}")
    public ContactResponse findById(
            @PathVariable Long id) {
        return contactService.findById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @PathVariable Long id) {
        contactService.deleteById(id);
    }

    @PutMapping("/{id}")
    public ContactResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request) {
        return contactService.update(id, request);
    }

    @PatchMapping("{id}")
    public ContactResponse partialUpdate(
            @PathVariable Long id,
            @Valid @RequestBody JsonNode changes) {
        return contactService.partialUpdate(id, changes);
    }
}
