package app.g_agent.repository;

import org.springframework.data.repository.CrudRepository;

import app.g_agent.model.Contact;

public interface ContactRepository extends CrudRepository<Contact, Integer>{

}
