package org.example.contactbook.repository;

import org.example.contactbook.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Added by r.tari, contact-book, 11/22/2026
 */
public interface ContactRepository extends JpaRepository<Contact,Long> {
}
