package app.g_agent.contact.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import app.g_agent.contact.model.Contact;

public interface ContactDocumentRepository extends JpaRepository<Contact, Long> {

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Contact c SET c.idCard = :fileUrl, c.idVersionId = :versionId, c.updatedBy = :updatedBy, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id AND c.organizationId = :orgId AND c.isDeleted = 0")
	int updatePassportId(@Param("id") Long id, @Param("orgId") Long organizationId,
			@Param("fileUrl") String fileUrl, @Param("versionId") String versionId,
			@Param("updatedBy") Long updatedBy);

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Contact c SET c.kraCard = :fileUrl, c.kraVersionId = :versionId, c.updatedBy = :updatedBy, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id AND c.organizationId = :orgId AND c.isDeleted = 0")
	int updateKraPin(@Param("id") Long id, @Param("orgId") Long organizationId,
			@Param("fileUrl") String fileUrl, @Param("versionId") String versionId,
			@Param("updatedBy") Long updatedBy);

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Contact c SET c.idCard = NULL, c.idVersionId = NULL, c.updatedBy = :updatedBy, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id AND c.organizationId = :orgId AND c.isDeleted = 0")
	int clearPassportId(@Param("id") Long id, @Param("orgId") Long organizationId,
			@Param("updatedBy") Long updatedBy);

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Contact c SET c.kraCard = NULL, c.kraVersionId = NULL, c.updatedBy = :updatedBy, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id AND c.organizationId = :orgId AND c.isDeleted = 0")
	int clearKraPin(@Param("id") Long id, @Param("orgId") Long organizationId,
			@Param("updatedBy") Long updatedBy);
}
