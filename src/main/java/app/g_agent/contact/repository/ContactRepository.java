package app.g_agent.contact.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import app.g_agent.contact.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

}
