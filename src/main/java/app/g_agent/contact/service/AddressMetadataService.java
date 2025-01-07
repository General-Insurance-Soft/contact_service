package app.g_agent.contact.service;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import app.g_agent.contact.dto.AddressMetadataDto;
import app.g_agent.contact.model.AddressMetadata;
import app.g_agent.contact.repository.AddressMetadataRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class AddressMetadataService {

	private static final Logger logger = LoggerFactory.getLogger(AddressMetadataService.class);

	private AddressMetadataRepository addressMetadataRepository;

	public AddressMetadataService(AddressMetadataRepository addressMetadataRepository) {
		this.addressMetadataRepository = addressMetadataRepository;

	}

	public void createAddressMetadata(HttpServletRequest request, AddressMetadataDto addressMetadataDto)
			throws Exception {

		AddressMetadata meta = new AddressMetadata();
		meta.setName(addressMetadataDto.getName());
		meta.setValue(addressMetadataDto.getValue());
		meta.setValueType(addressMetadataDto.getValueType());
		addressMetadataRepository.save(meta);

	}

	public void createAddressMetadata(AddressMetadata addressMetadata) {

		addressMetadataRepository.save(addressMetadata);

	}

	public void deleteAddressMetadata(Set<AddressMetadata> addressMetadata) {

		addressMetadataRepository.deleteAll(addressMetadata);

	}

//	public void updateContact(HttpServletRequest request, ContactDto contactDto, Long id) throws Exception {
//		Contact contact = this.getContactById(id);
//		if (contactDto.getContact() != null) {
//			if (!contactDto.getContact().isEmpty()) {
//				Set<Contact> contacts = new HashSet<>(contactRepository.findAllById(contactDto.getContact()));
//				contact.setContact(contacts);
//			}
//
//		}
//
//		if (contactDto.getName() != null) {
//			if (contactDto.getName().trim().replaceAll("\\s", "") != "") {
//				contact.setName(contactDto.getName());
//			}
//
//		}
//		logger.info("Valuew extracted from jwt for user-id ===============> "
//				+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));
//		int userId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "user-id");
//		contact.setUpdatedBy(Long.valueOf(userId));
//
//		try {
//			contactRepository.save(contact);
//		} catch (DataIntegrityViolationException ex) {
//			if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
//				logger.info("Role error ==========> id: " + ex.getMessage());
//				throw new Exception("This contact group already exists.");
//			}
//			throw ex; // Rethrow if not related to constraint violation
//		}
//
//	}
//
//	public void deleteContact(Long id) throws Exception {
//
//		logger.info("Delete contact group id ===============> " + id);
//
//		contactRepository.deleteById(id);
//
//	}

}
