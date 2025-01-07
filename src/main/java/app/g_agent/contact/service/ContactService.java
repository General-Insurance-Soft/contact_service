package app.g_agent.contact.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.g_agent.contact.dto.ContactDto;
import app.g_agent.contact.model.Address;
import app.g_agent.contact.model.AddressMetadata;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.repository.ContactRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class ContactService {

	private static final Logger logger = LoggerFactory.getLogger(ContactService.class);

	private ContactRepository contactRepository;
	private JwtService jwtService;
	private AddressMetadataService addressMetadataService;
	private AddressService addressService;

	public ContactService(ContactRepository contactRepository, JwtService jwtService,
			AddressMetadataService addressMetadataService, AddressService addressService) {
		this.contactRepository = contactRepository;
		this.contactRepository = contactRepository;
		this.jwtService = jwtService;
		this.addressMetadataService = addressMetadataService;
		this.addressService = addressService;
	}

	public Contact getContactById(Long id) throws Exception {

		Optional<Contact> contact = contactRepository.getContactById(id);
		if (contact.isPresent()) {
			return contact.get();
		} else {
			throw new Exception("The Contact does not exist");
		}

	}

	@Transactional
	public void createContact(HttpServletRequest request, ContactDto contactDto) throws Exception {
		Contact contact = new Contact();

		int userId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "user-id");

		if (contactDto.getAddressDto() != null) {
			Address address = new Address();

			if (contactDto.getAddressDto().getAddressMetadataDto() != null) {
				Set<AddressMetadata> addressMetadata = new HashSet<>();
				contactDto.getAddressDto().getAddressMetadataDto().forEach(metadata -> {
					AddressMetadata meta = new AddressMetadata();
					meta.setName(metadata.getName());
					meta.setValue(metadata.getValue());
					meta.setValueType(metadata.getValueType());
					addressMetadata.add(meta);
					addressMetadataService.createAddressMetadata(meta);
				});

				address.setAddressMetadata(addressMetadata);
			}

			address.setAddress(contactDto.getAddressDto().getAddress());
			address.setAdministrativeArea(contactDto.getAddressDto().getAdministrativeArea());
			address.setCountryCode(contactDto.getAddressDto().getCountryCode());
			address.setLocality(contactDto.getAddressDto().getLocality());
			address.setPostalCode(contactDto.getAddressDto().getPostalCode());
			address.setTown(contactDto.getAddressDto().getTown());
			addressService.createAddress(address);
			contact.setAddress(address);
		}

		logger.debug("Value extracted from jwt for user-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));

		logger.debug("Value extracted from jwt for organization-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		logger.info("Value of gender ===============> " + contactDto.getGender());

		contact.setUpdatedBy(Long.valueOf(userId));
		contact.setPhone(contactDto.getPhone());
		contact.setEmail(contactDto.getEmail());
		contact.setFirstName(contactDto.getFirstName());
		contact.setGender(contactDto.getGender());
		contact.setIdCard(contactDto.getIdCard());
		contact.setIdNumber(contactDto.getIdNumber());
		contact.setLastName(contactDto.getLastName());
		contact.setSecondName(contactDto.getSecondName());

		try {
			contactRepository.save(contact);
		} catch (DataIntegrityViolationException ex) {
			if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
				logger.info("Role error ==========> id: " + ex.getMessage());
				throw new Exception("This contact already exists.");
			}
			throw ex; // Rethrow if not related to constraint violation
		}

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
