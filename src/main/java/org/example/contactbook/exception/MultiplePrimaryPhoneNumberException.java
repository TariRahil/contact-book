package org.example.contactbook.exception;

/**
 * Added by r.tari, contact-book, 12/8/2026
 */
public class MultiplePrimaryPhoneNumberException extends RuntimeException{
    public MultiplePrimaryPhoneNumberException(){
        super("A contact cannot have more than one primary phone number.");
    }
}
