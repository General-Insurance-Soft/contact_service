package app.g_agent.contact.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.g_agent.contact.dto.AddressDto;
import app.g_agent.contact.dto.AddressMetadataDto;
import app.g_agent.contact.dto.ContactDto;
import app.g_agent.contact.model.Address;
import app.g_agent.contact.model.AddressMetadata;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.repository.ContactRepository;
import app.g_agent.contact.system.exception.DuplicateContactException;
import jakarta.servlet.http.HttpServletRequest;
import app.g_agent.contact.dto.ContactSaveResponse;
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
	public ContactSaveResponse createContact(HttpServletRequest request, ContactDto contactDto) throws Exception {
		logger.info("Attempting to createcontact ===============> ");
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
			logger.debug("Contact after saving: {}", contact.getFirstName() + " " + contact.getLastName()+ " " + contact.getId());
			return new ContactSaveResponse() {
				{
					setUserId(contact.getId().toString());
				}
			};
		} catch (DataIntegrityViolationException ex) {
			if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
				logger.info("Role error ==========> id: " + ex.getMessage());
				throw new DuplicateContactException("This contact already exists.");
			}
			throw ex; // Rethrow if not related to constraint violation
		}

	}

	@Transactional
	public void updateContact(HttpServletRequest request, ContactDto contactDto, Long id) throws Exception {
		Optional<Contact> contactOpt = contactRepository.getContactByIdAndOrganizationId(id,
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		if (contactOpt.isEmpty()) {
			throw new Exception("The contact cannot be found");
		}

		Contact contact = contactOpt.get();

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

			address.setId(id);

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
		logger.info("Delete contact service  =======>");

		Optional<Contact> contactOpt = contactRepository.getContactByIdAndOrganizationId(id,
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		if (contactOpt.isPresent()) {
			addressMetadataService.deleteAddressMetadata(contactOpt.get().getAddress().getAddressMetadata());
			contactRepository.delete(contactOpt.get());
		} else {
			throw new Exception("The contact cannot be found");
		}

	}

	public ContactDto getContact(HttpServletRequest request, Long id) throws Exception {
		logger.info("Get contact service =======>");

		Optional<Contact> contactOpt = contactRepository.getContactByIdAndOrganizationId(id,
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		if (contactOpt.isPresent()) {

			ContactDto contactDto = new ContactDto();
			AddressDto addressDto = new AddressDto();
			Set<AddressMetadataDto> addressMetadataDto = new HashSet<AddressMetadataDto>();

			contactOpt.get().getAddress().getAddressMetadata().forEach(meta -> {
				AddressMetadataDto addressMetaDto = new AddressMetadataDto();
				addressMetaDto.setCreatedAt(meta.getCreatedAt());
				addressMetaDto.setId(meta.getId());
				addressMetaDto.setName(meta.getName());
				addressMetaDto.setUpdatedAt(meta.getUpdatedAt());
				addressMetaDto.setValue(meta.getValue());
				addressMetaDto.setValueType(meta.getValueType());
				addressMetadataDto.add(addressMetaDto);
			});

			addressDto.setAddress(contactOpt.get().getAddress().getAddress());
			addressDto.setAddressMetadataDto(addressMetadataDto);
			addressDto.setAdministrativeArea(contactOpt.get().getAddress().getAdministrativeArea());
			addressDto.setCountryCode(contactOpt.get().getAddress().getCountryCode());
			addressDto.setCreatedAt(contactOpt.get().getAddress().getCreatedAt());
			addressDto.setId(contactOpt.get().getAddress().getId());
			addressDto.setLocality(contactOpt.get().getAddress().getLocality());
			addressDto.setPostalCode(contactOpt.get().getAddress().getPostalCode());
			addressDto.setTown(contactOpt.get().getAddress().getTown());
			addressDto.setUpdatedAt(contactOpt.get().getAddress().getUpdatedAt());

			contactDto.setAddressDto(addressDto);
			contactDto.setUpdatedAt(contactOpt.get().getUpdatedAt());
			contactDto.setUpdatedBy(contactOpt.get().getUpdatedBy());
			contactDto.setCreatedAt(contactOpt.get().getCreatedAt());
			contactDto.setEmail(contactOpt.get().getEmail());
			contactDto.setFirstName(contactOpt.get().getFirstName());
			contactDto.setGender(contactOpt.get().getGender());
			contactDto.setId(contactOpt.get().getId());
			contactDto.setIdCard(contactOpt.get().getIdCard());
			contactDto.setIdNumber(contactOpt.get().getIdNumber());
			contactDto.setLastName(contactOpt.get().getLastName());
			contactDto.setPhone(contactOpt.get().getPhone());
			contactDto.setSecondName(contactOpt.get().getSecondName());

			return contactDto;

		} else {
			throw new Exception("The contact does not exist");

		}
	}

	public List<ContactDto> getContact(HttpServletRequest request) throws Exception {
		logger.info("Get contact service =======>");

		Optional<List<Contact>> contactOpt = contactRepository.getContactByOrganizationId(
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		if (contactOpt.isPresent()) {

			List<ContactDto> contactDtoList = new ArrayList<ContactDto>();

			contactOpt.get().forEach(cont -> {

				ContactDto contactDto = new ContactDto();
				AddressDto addressDto = new AddressDto();
				Set<AddressMetadataDto> addressMetadataDto = new HashSet<AddressMetadataDto>();

				cont.getAddress().getAddressMetadata().forEach(meta -> {
					AddressMetadataDto addressMetaDto = new AddressMetadataDto();
					addressMetaDto.setCreatedAt(meta.getCreatedAt());
					addressMetaDto.setId(meta.getId());
					addressMetaDto.setName(meta.getName());
					addressMetaDto.setUpdatedAt(meta.getUpdatedAt());
					addressMetaDto.setValue(meta.getValue());
					addressMetaDto.setValueType(meta.getValueType());
					addressMetadataDto.add(addressMetaDto);
				});

				addressDto.setAddress(cont.getAddress().getAddress());
				addressDto.setAddressMetadataDto(addressMetadataDto);
				addressDto.setAdministrativeArea(cont.getAddress().getAdministrativeArea());
				addressDto.setCountryCode(cont.getAddress().getCountryCode());
				addressDto.setCreatedAt(cont.getAddress().getCreatedAt());
				addressDto.setId(cont.getAddress().getId());
				addressDto.setLocality(cont.getAddress().getLocality());
				addressDto.setPostalCode(cont.getAddress().getPostalCode());
				addressDto.setTown(cont.getAddress().getTown());
				addressDto.setUpdatedAt(cont.getAddress().getUpdatedAt());

				contactDto.setAddressDto(addressDto);
				contactDto.setUpdatedAt(cont.getUpdatedAt());
				contactDto.setUpdatedBy(cont.getUpdatedBy());
				contactDto.setCreatedAt(cont.getCreatedAt());
				contactDto.setEmail(cont.getEmail());
				contactDto.setFirstName(cont.getFirstName());
				contactDto.setGender(cont.getGender());
				contactDto.setId(cont.getId());
				contactDto.setIdCard(cont.getIdCard());
				contactDto.setIdNumber(cont.getIdNumber());
				contactDto.setLastName(cont.getLastName());
				contactDto.setPhone(cont.getPhone());
				contactDto.setSecondName(cont.getSecondName());

				contactDtoList.add(contactDto);

			});

			return contactDtoList;

		} else {
			throw new Exception("No contacts found for this orgnization");

		}
	}

	public List<ContactDto> getContactsByIds(HttpServletRequest request, List<Long> contactIds) throws Exception {
		logger.info("Get contact service by IDs =======>");
	
		Long organizationId = Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));
	
		List<Contact> contacts = contactRepository.findByIdsAndOrganizationId(contactIds, organizationId);
	
		if (contacts.isEmpty()) {
			List<ContactDto> emptyList = new ArrayList<>();
			return emptyList;
		}

		Map<String, String> adressMapper = new HashMap<>();
	
		List<ContactDto> contactDtoList = new ArrayList<>();
	
		for (Contact cont : contacts) {
			ContactDto contactDto = new ContactDto();
			AddressDto addressDto = new AddressDto();
			Set<AddressMetadataDto> addressMetadataDto = new HashSet<>();
	
			cont.getAddress().getAddressMetadata().forEach(meta -> {
				AddressMetadataDto addressMetaDto = new AddressMetadataDto();
				addressMetaDto.setCreatedAt(meta.getCreatedAt());
				addressMetaDto.setId(meta.getId());
				addressMetaDto.setName(meta.getName());
				addressMetaDto.setUpdatedAt(meta.getUpdatedAt());
				addressMetaDto.setValue(meta.getValue());
				addressMetaDto.setValueType(meta.getValueType());
				addressMetadataDto.add(addressMetaDto);
			});
	
			addressDto.setAddress(cont.getAddress().getAddress());
			addressDto.setAddressMetadataDto(addressMetadataDto);
			addressDto.setAdministrativeArea(cont.getAddress().getAdministrativeArea());
			addressDto.setCountryCode(cont.getAddress().getCountryCode());
			addressDto.setCreatedAt(cont.getAddress().getCreatedAt());
			addressDto.setId(cont.getAddress().getId());
			addressDto.setLocality(cont.getAddress().getLocality());
			addressDto.setPostalCode(cont.getAddress().getPostalCode());
			addressDto.setTown(cont.getAddress().getTown());
			addressDto.setUpdatedAt(cont.getAddress().getUpdatedAt());
	
			contactDto.setAddressDto(addressDto);
			contactDto.setUpdatedAt(cont.getUpdatedAt());
			contactDto.setUpdatedBy(cont.getUpdatedBy());
			contactDto.setCreatedAt(cont.getCreatedAt());
			contactDto.setEmail(cont.getEmail());
			contactDto.setFirstName(cont.getFirstName());
			contactDto.setGender(cont.getGender());
			contactDto.setId(cont.getId());
			contactDto.setIdCard(cont.getIdCard());
			contactDto.setIdNumber(cont.getIdNumber());
			contactDto.setLastName(cont.getLastName());
			contactDto.setPhone(cont.getPhone());
			contactDto.setSecondName(cont.getSecondName());
	
			contactDtoList.add(contactDto);
		}
	
		return contactDtoList;
	}
	

}
