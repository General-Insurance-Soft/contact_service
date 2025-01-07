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
		int orgId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");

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

		contact.setOrganizationId(Long.valueOf(orgId));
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

	@Transactional
	public void updateContact(HttpServletRequest request, ContactDto contactDto, Long id) throws Exception {
		Contact contact = contactRepository.getReferenceById(id);

		addressMetadataService.deleteAddressMetadata(contact.getAddress().getAddressMetadata());

		int userId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "user-id");
		int orgId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");

		if (contactDto.getAddressDto() != null) {
			Address address = contact.getAddress();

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

			if (contactDto.getAddressDto().getAddress() != null) {
				address.setAddress(contactDto.getAddressDto().getAddress());
			}

			if (contactDto.getAddressDto().getAdministrativeArea() != null) {
				address.setAdministrativeArea(contactDto.getAddressDto().getAdministrativeArea());
			}

			if (contactDto.getAddressDto().getCountryCode() != null) {
				address.setCountryCode(contactDto.getAddressDto().getCountryCode());
			}

			if (contactDto.getAddressDto().getLocality() != null) {
				address.setLocality(contactDto.getAddressDto().getLocality());
			}

			if (contactDto.getAddressDto().getPostalCode() != null) {
				address.setPostalCode(contactDto.getAddressDto().getPostalCode());
			}

			if (contactDto.getAddressDto().getTown() != null) {
				address.setTown(contactDto.getAddressDto().getTown());
			}

			addressService.updateAddress(address);
			contact.setAddress(address);
		}

		logger.debug("Value extracted from jwt for user-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));

		logger.debug("Value extracted from jwt for organization-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		logger.info("Value of gender ===============> " + contactDto.getGender());

		contact.setId(id);
		contact.setUpdatedBy(Long.valueOf(userId));
		contact.setOrganizationId(Long.valueOf(orgId));

		if (contactDto.getPhone() != null) {
			contact.setPhone(contactDto.getPhone());
		}

		if (contactDto.getEmail() != null) {
			contact.setEmail(contactDto.getEmail());
		}

		if (contactDto.getFirstName() != null) {
			contact.setFirstName(contactDto.getFirstName());
		}

		if (contactDto.getGender() != null) {
			contact.setGender(contactDto.getGender());
		}

		if (contactDto.getIdCard() != null) {
			contact.setIdCard(contactDto.getIdCard());
		}

		if (contactDto.getIdNumber() != null) {
			contact.setIdNumber(contactDto.getIdNumber());
		}

		if (contactDto.getLastName() != null) {
			contact.setLastName(contactDto.getLastName());
		}

		if (contactDto.getSecondName() != null) {
			contact.setSecondName(contactDto.getSecondName());
		}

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

	@Transactional
	public void deleteContact(HttpServletRequest request, Long id) throws Exception {
		logger.debug("Value extracted from jwt for organization-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		Optional<Contact> contactOpt = contactRepository.getContactByIdAndOrganizationId(id,
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		if (contactOpt.isPresent()) {
			addressMetadataService.deleteAddressMetadata(contactOpt.get().getAddress().getAddressMetadata());
			contactRepository.delete(contactOpt.get());
		}

	}
}
