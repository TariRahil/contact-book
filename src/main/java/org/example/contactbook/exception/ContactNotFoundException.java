package org.example.contactbook.exception;

/**
 * Added by r.tari, contact-book, 11/30/2026
 */
public class ContactNotFoundException extends RuntimeException {
    public ContactNotFoundException(Long id) {
        super("Contact Not Found With Id: " + id);
    }
}
