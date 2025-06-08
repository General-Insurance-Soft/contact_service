package app.g_agent.contact.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.g_agent.contact.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long>, JpaSpecificationExecutor<Contact> {

	@Query("SELECT c FROM Contact c WHERE c.id = :id AND c.isDeleted = 0")
	Optional<Contact> getContactById(@Param("id") Long id);

	@Query("SELECT c FROM Contact c WHERE c.id = :id AND c.organizationId = :orgId AND c.isDeleted = 0")
	Optional<Contact> getContactByIdAndOrganizationId(@Param("id") Long id, @Param("orgId") Long organizationId);

	@Query("SELECT c FROM Contact c WHERE c.organizationId = :orgId AND c.isDeleted = 0")
	Page<Contact> getByOrganizationId(Pageable pageable, @Param("orgId") Long organizationId);

	@Query("SELECT c FROM Contact c WHERE c.id IN :ids AND c.organizationId = :orgId  AND c.isDeleted = 0")
	List<Contact> findByIdsAndOrganizationId(@Param("ids") List<Long> ids, @Param("orgId") Long organizationId);

}
