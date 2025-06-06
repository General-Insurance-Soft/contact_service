package app.g_agent.contact.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import app.g_agent.contact.model.ContactGroup;

@Repository
public interface ContactGroupRepository extends JpaRepository<ContactGroup, Long> {
    Optional<ContactGroup> getContactGroupById(Long id);

    Optional<List<ContactGroup>> getContactGroupByOrganizationId(Long organizationId);

    Optional<ContactGroup> findByIdAndOrganizationId(Long id, int organizationId);

    @Query("SELECT cg FROM ContactGroup cg LEFT JOIN FETCH cg.contact WHERE cg.id = :id AND cg.organizationId = :organizationId")
    Optional<ContactGroup> findByIdAndOrganizationIdWithContacts(@Param("id") Long id,
            @Param("organizationId") Long organizationId);

    @Query(value = """
                SELECT cg, COUNT(cg_contacts.id) AS contactCount
                FROM ContactGroup cg
                LEFT JOIN cg.contact cg_contacts
                WHERE cg.organizationId = :organizationId
                GROUP BY cg.id
            """, countQuery = """
                SELECT COUNT(cg)
                FROM ContactGroup cg
                WHERE cg.organizationId = :organizationId
            """)
    List<Object[]> findAllWithContactCount(Pageable pageable, @Param("organizationId") Long organizationId);

}
