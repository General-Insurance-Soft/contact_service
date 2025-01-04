package app.g_agent.contact.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.g_agent.contact.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {
	Optional<Contact> getContactById(Long id);

}
