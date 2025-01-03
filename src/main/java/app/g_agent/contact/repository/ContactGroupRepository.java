package app.g_agent.contact.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import app.g_agent.contact.model.ContactGroup;

@Repository
public interface ContactGroupRepository extends JpaRepository<ContactGroup, Long> {
	Optional<ContactGroup> getContactGroupById(Long id);

	Optional<List<ContactGroup>> getContactGroupByOrganizationId(Long organizationId);
}
