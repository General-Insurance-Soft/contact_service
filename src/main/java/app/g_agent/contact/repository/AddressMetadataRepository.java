package app.g_agent.contact.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import app.g_agent.contact.model.AddressMetadata;

public interface AddressMetadataRepository extends JpaRepository<AddressMetadata, Long> {

}
