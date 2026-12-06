package org.example.contactbook.entity;

import jakarta.persistence.*;
import org.example.contactbook.dto.contact.PhoneNumberRequest;

import java.util.Optional;

/**
 * Added by r.tari, contact-book, 11/22/2026
 */

@Entity
@Table(name = "phone_numbers")
public class PhoneNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_number", nullable = false, length = 30)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "phone_type", nullable = false, length = 30)
    private PhoneType phoneType;

    @Column(name = "is_primary")
    private boolean isPrimary = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contact_id",  nullable = false)
    private Contact contact;

    protected PhoneNumber() {
    }

    public static PhoneNumber create(PhoneNumberRequest request) {
        PhoneNumber phoneNumber = new PhoneNumber();
        phoneNumber.phoneNumber = request.phoneNumber();
        phoneNumber.phoneType = request.phoneType();
        phoneNumber.isPrimary = request.primary();

        return phoneNumber;
    }

    public Long getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public PhoneType getPhoneType() {
        return phoneType;
    }

    public boolean isPrimary() {
        return isPrimary;
    }

    public Contact getContact() {
        return contact;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setPhoneType(PhoneType phoneType) {
        this.phoneType = phoneType;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }
}
