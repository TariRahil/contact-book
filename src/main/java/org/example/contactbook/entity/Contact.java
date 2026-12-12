package org.example.contactbook.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.contactbook.dto.contact.ContactRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Added by r.tari, contact-book, 11/22/2026
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150)
    private String department;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "notes")
    private String notes;

    @Column(name = "favorite", nullable = false)
    private Boolean favorite = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(
            mappedBy = "contact",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PhoneNumber> phoneNumbers = new ArrayList<>();

    public static Contact create(ContactRequest request) {
        Contact contact = new Contact();

        contact.department = request.department();
        contact.firstName = request.firstName();
        contact.lastName = request.lastName();
        contact.email = request.email();
        contact.notes = request.notes();
        contact.favorite = request.favorite();

        return contact;
    }

    public void update(ContactRequest request) {
        this.department = request.department();
        this.firstName = request.firstName();
        this.lastName = request.lastName();
        this.email = request.email();
        this.notes = request.notes();
        this.favorite = request.favorite();
    }

    public void updateFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void updateLastName(String lastName) {
        this.lastName = lastName;
    }

    public void updateEmail(String email) {
        this.email = email;
    }

    public void updateNotes(String notes) {
        this.notes = notes;
    }

    public void updateFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public void updateDepartment(String department) {
        this.department = department;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addPhoneNumber(PhoneNumber phoneNumber) {
        phoneNumbers.add(phoneNumber);
        phoneNumber.setContact(this);
    }

    public void removePhoneNumber(PhoneNumber phoneNumber) {
        phoneNumbers.remove(phoneNumber);
        phoneNumber.setContact(null);
    }
}
