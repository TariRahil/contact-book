package org.example.contactbook.exception;

/**
 * Added by r.tari, contact-book, 12/6/2026
 */
public class InvalidPhoneNumberException extends RuntimeException {
    public InvalidPhoneNumberException(Long id) {
        super("Phone number does not belong to this contact: " + id);
    }
}
