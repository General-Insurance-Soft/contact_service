package app.g_agent.contact.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.g_agent.contact.model.Contact;
import app.g_agent.contact.model.ContactGroup;

public interface ContactRepository extends JpaRepository<Contact, Long> {
	Optional<Contact> getContactById(Long id);

	Optional<Contact> getContactByIdAndOrganizationId(Long id, Long organizationId);

	Optional<List<Contact>> getContactByOrganizationId(Long organizationId);
}
