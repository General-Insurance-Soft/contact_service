package app.g_agent.contact.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import app.g_agent.contact.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

}
