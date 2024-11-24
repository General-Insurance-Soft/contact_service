package app.g_agent.contact.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import app.g_agent.contact.model.Contact;

public interface ContactRepository extends CrudRepository<Contact, UUID>{

}
