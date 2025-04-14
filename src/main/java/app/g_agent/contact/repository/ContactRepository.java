package app.g_agent.contact.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.g_agent.contact.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {
	Optional<Contact> getContactById(Long id);

	Optional<Contact> getContactByIdAndOrganizationId(Long id, Long organizationId);

	Page<Contact> getByOrganizationId(Pageable pageable, Long organizationId);

	@Query("SELECT c FROM Contact c WHERE c.id IN :ids AND c.organizationId = :orgId")
	List<Contact> findByIdsAndOrganizationId(@Param("ids") List<Long> ids, @Param("orgId") Long organizationId);

}
