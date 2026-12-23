package app.g_agent.contact.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import app.g_agent.contact.dto.AddressDto;
import app.g_agent.contact.dto.AddressMetadataDto;
import app.g_agent.contact.dto.AdministrativeAreaDto;
import app.g_agent.contact.dto.ContactDto;
import app.g_agent.contact.dto.ContactGroupDto;
import app.g_agent.contact.model.Address;
import app.g_agent.contact.model.AddressMetadata;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.model.ContactGroup;
import app.g_agent.contact.repository.ContactGroupRepository;
import app.g_agent.contact.repository.ContactRepository;
import app.g_agent.contact.repository.ContactSpecification;
import app.g_agent.contact.system.exception.DuplicateContactException;
import jakarta.servlet.http.HttpServletRequest;
import app.g_agent.contact.dto.ContactSaveResponse;
import app.g_agent.contact.dto.ContactSearchRequest;
import app.g_agent.contact.dto.UserDto;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import app.g_agent.contact.service.RemoteContactService;

@Service
public class ContactService {

	private static final Logger logger = LoggerFactory.getLogger(ContactService.class);

	private ContactRepository contactRepository;
	private JwtService jwtService;
	private AddressMetadataService addressMetadataService;
	private AddressService addressService;
	private ContactGroupRepository contactGroupRepository;
	private ContactDocumentService contactDocumentService;
	// private RestTemplate restTemplate;
	@Autowired
	private AdministrativeAreaClient administrativeAreaClient;

	@Autowired
	RemoteContactService remoteContactService;

	public ContactService(ContactRepository contactRepository, JwtService jwtService,
			AddressMetadataService addressMetadataService, AddressService addressService,
			ContactGroupRepository contactGroupRepository, ContactDocumentService contactDocumentService
	// , RestTemplate restTemplate
	) {
		this.contactRepository = contactRepository;
		this.contactRepository = contactRepository;
		this.jwtService = jwtService;
		this.addressMetadataService = addressMetadataService;
		this.addressService = addressService;
		this.contactGroupRepository = contactGroupRepository;
		this.contactDocumentService = contactDocumentService;
		// this.restTemplate = restTemplate;
	}

	public Contact getContactById(Long id) throws Exception {

		Optional<Contact> contact = contactRepository.getContactById(id);
		if (contact.isPresent()) {
			return contact.get();
		} else {
			throw new Exception("The Contact does not exist");
		}

	}

	@Transactional(rollbackFor = Exception.class)
	public ContactSaveResponse createContact(HttpServletRequest request, ContactDto contactDto,
			List<MultipartFile> files) throws Exception {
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

		if (contactDto.getContactGroupDto() != null) {
			Set<Long> groupIds = contactDto.getContactGroupDto()
					.stream()
					.map(ContactGroupDto::getId)
					.collect(Collectors.toSet());
			Set<ContactGroup> contactGroups = new HashSet<>(contactGroupRepository.findAllById(groupIds));
			contact.setContactGroup(contactGroups);
		}

		logger.debug("Value extracted from jwt for user-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));

		logger.debug("Value extracted from jwt for organization-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		logger.info("Value of gender ===============> " + contactDto.getGender());

		contact.setOrganizationId(Long.valueOf(orgId));
		contact.setUpdatedBy(Long.valueOf(userId));
		contact.setPhone(contactDto.getPhone());
		contact.setDateOfBirth(contactDto.getDateOfBirth());
		contact.setEmail(contactDto.getEmail());
		contact.setFirstName(contactDto.getFirstName());
		contact.setGender(contactDto.getGender());
		contact.setIdCard(contactDto.getIdCard());
		contact.setKraCard(contactDto.getKraCard());
		contact.setIdNumber(contactDto.getIdNumber());
		contact.setKraVersionId(contactDto.getKraVersionId());
		contact.setIdVersionId(contactDto.getIdVersionId());
		contact.setLastName(contactDto.getLastName());
		contact.setSecondName(contactDto.getSecondName());

		try {
			contactRepository.save(contact);
			contactDocumentService.uploadFiles(request, contact.getId(), files);
			logger.debug("Contact after saving: {}",
					contact.getFirstName() + " " + contact.getLastName() + " " + contact.getId());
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

	@Transactional(rollbackFor = Exception.class)
	public void updateContact(HttpServletRequest request, ContactDto contactDto, Long id,
			List<MultipartFile> files) throws Exception {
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
		if (contactDto.isDateOfBirthProvided()) {
			contact.setDateOfBirth(contactDto.getDateOfBirth());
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

		if (contactDto.getKraCard() != null) {
			contact.setKraCard(contactDto.getKraCard());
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

		Set<Long> groupIds = contactDto.getContactGroupDto()
				.stream()
				.map(ContactGroupDto::getId)
				.collect(Collectors.toSet());
		Set<ContactGroup> contactGroups = new HashSet<>(contactGroupRepository.findAllById(groupIds));
		contact.setContactGroup(contactGroups);

		try {
			contactRepository.save(contact);
			contactDocumentService.uploadFiles(request, id, files);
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
			Contact contact = contactOpt.get();
			contact.setIsDeleted(1L);
			// addressMetadataService.deleteAddressMetadata(contactOpt.get().getAddress().getAddressMetadata());
			contactRepository.save(contact);
			// contactRepository.delete(contactOpt.get());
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
			contactDto.setDateOfBirth(contactOpt.get().getDateOfBirth());
			contactDto.setEmail(contactOpt.get().getEmail());
			contactDto.setFirstName(contactOpt.get().getFirstName());
			contactDto.setGender(contactOpt.get().getGender());
			contactDto.setId(contactOpt.get().getId());
			contactDto.setIdCard(contactDocumentService.createPresignedGetUrl(contactOpt.get().getIdCard()));
			contactDto.setKraCard(contactDocumentService.createPresignedGetUrl(contactOpt.get().getKraCard()));
			contactDto.setIdNumber(contactOpt.get().getIdNumber());
			contactDto.setKraVersionId(contactOpt.get().getKraVersionId());
			contactDto.setIdVersionId(contactOpt.get().getIdVersionId());
			contactDto.setLastName(contactOpt.get().getLastName());
			contactDto.setPhone(contactOpt.get().getPhone());
			contactDto.setSecondName(contactOpt.get().getSecondName());

			Set<ContactGroupDto> contactGroupDtos = contactOpt.get().getContactGroup()
					.stream()
					.map(group -> {
						ContactGroupDto dto = new ContactGroupDto();
						dto.setId(group.getId());
						dto.setName(group.getName());
						// Add other fields as needed
						return dto;
					})
					.collect(Collectors.toSet());

			contactDto.setContactGroupDto(contactGroupDtos);

			return contactDto;

		} else {
			throw new Exception("The contact does not exist");

		}

	}

	public void deleteContactFile(HttpServletRequest request, Long id, String fileField) throws Exception {
		contactDocumentService.deleteFile(request, id, fileField);
	}

	public Map<String, Object> getContact(HttpServletRequest request, MultiValueMap<String, String> headers, int page,
			int size) throws Exception {

		Long orgId = Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));
		logger.info("Get contact(s) service orgid =======> " + orgId);
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<Contact> contactPage = contactRepository.getByOrganizationId(pageable, orgId);

		Set<Long> updatedByUsers = new HashSet<Long>();
		Set<Long> adminAreasIds = new HashSet<>();

		Page<ContactDto> contacts = contactPage.map(cont -> {
			ContactDto contactDto = new ContactDto();
			AddressDto addressDto = new AddressDto();

			Set<AddressMetadataDto> addressMetadataDto = new HashSet<AddressMetadataDto>();

			cont.getAddress().getAddressMetadata().forEach(meta -> {
				logger.debug("Loop found contacts =======> " + meta.getId());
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

			extractAreasIds(cont, adminAreasIds);

			contactDto.setAddressDto(addressDto);
			contactDto.setUpdatedAt(cont.getUpdatedAt());
			contactDto.setUpdatedBy(cont.getUpdatedBy());

			updatedByUsers.add(cont.getUpdatedBy());

			contactDto.setCreatedAt(cont.getCreatedAt());
			contactDto.setDateOfBirth(cont.getDateOfBirth());
			contactDto.setEmail(cont.getEmail());
			contactDto.setFirstName(cont.getFirstName());
			contactDto.setGender(cont.getGender());
			contactDto.setId(cont.getId());
			contactDto.setIdCard(cont.getIdCard());
			contactDto.setKraCard(cont.getKraCard());
			contactDto.setIdNumber(cont.getIdNumber());
			contactDto.setKraVersionId(cont.getKraVersionId());
			contactDto.setIdVersionId(cont.getIdVersionId());
			contactDto.setLastName(cont.getLastName());
			contactDto.setPhone(cont.getPhone());
			contactDto.setSecondName(cont.getSecondName());

			Set<ContactGroupDto> contactGroupDtos = cont.getContactGroup()
					.stream()
					.map(group -> {
						ContactGroupDto dto = new ContactGroupDto();
						dto.setId(group.getId());
						dto.setName(group.getName());
						// Add other fields as needed
						return dto;
					})
					.collect(Collectors.toSet());

			contactDto.setContactGroupDto(contactGroupDtos);

			return contactDto;
		});

		List<UserDto> updatedByUsersData = remoteContactService.getUpdatedByData(updatedByUsers, headers);
		List<AdministrativeAreaDto> adminAreasData = getAdministrativeAreasData(adminAreasIds, headers);

		Map<String, Object> response = new HashMap<>();
		response.put("totalElements", contacts.getTotalElements());
		response.put("totalPages", contacts.getTotalPages());
		response.put("currentPage", contacts.getNumber());

		response.put("updatedBy", updatedByUsersData);
		response.put("administrative_areas", adminAreasData);

		response.put("contacts", contacts.getContent());

		return response;

	}

	public Map<String, Object> getContactsByIds(HttpServletRequest request, MultiValueMap<String, String> headers,
			List<Long> contactIds) throws Exception {
		logger.info("Get contact service by IDs =======>");

		Long organizationId = Long
				.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		List<Contact> contacts = contactRepository.findByIdsAndOrganizationId(contactIds, organizationId);

		if (contacts.isEmpty()) {
			Map<String, Object> emptyMap = new HashMap<>();
			return emptyMap;
		}

		Set<Long> adminAreasIds = new HashSet<>();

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

			addressDto.setAdministrativeArea(cont.getAddress().getAdministrativeArea());
			addressDto.setCountryCode(cont.getAddress().getCountryCode());
			addressDto.setLocality(cont.getAddress().getLocality());
			addressDto.setTown(cont.getAddress().getTown());

			adminAreasIds = extractAreasIds(cont, adminAreasIds);

			addressDto.setAddress(cont.getAddress().getAddress());
			addressDto.setAddressMetadataDto(addressMetadataDto);
			addressDto.setCreatedAt(cont.getAddress().getCreatedAt());
			addressDto.setId(cont.getAddress().getId());
			addressDto.setPostalCode(cont.getAddress().getPostalCode());
			addressDto.setUpdatedAt(cont.getAddress().getUpdatedAt());
			contactDto.setAddressDto(addressDto);
			contactDto.setUpdatedAt(cont.getUpdatedAt());
			contactDto.setUpdatedBy(cont.getUpdatedBy());
			contactDto.setCreatedAt(cont.getCreatedAt());
			contactDto.setDateOfBirth(cont.getDateOfBirth());
			contactDto.setEmail(cont.getEmail());
			contactDto.setFirstName(cont.getFirstName());
			contactDto.setGender(cont.getGender());
			contactDto.setId(cont.getId());
			contactDto.setIdCard(cont.getIdCard());
			contactDto.setKraVersionId(cont.getKraVersionId());
			contactDto.setIdVersionId(cont.getIdVersionId());
			contactDto.setKraCard(cont.getKraCard());
			contactDto.setIdNumber(cont.getIdNumber());
			contactDto.setLastName(cont.getLastName());
			contactDto.setPhone(cont.getPhone());
			contactDto.setSecondName(cont.getSecondName());

			contactDtoList.add(contactDto);
		}

		List<AdministrativeAreaDto> adminAreasData = getAdministrativeAreasData(adminAreasIds, headers);

		Map<String, Object> finalData = new HashMap<>();
		finalData.put("contacts", contactDtoList);
		List<Map<String, Object>> localityMap = new ArrayList<Map<String, Object>>();
		adminAreasData.forEach(adminArea -> {
			Map<String, Object> adminAreaMap = new HashMap<>();
			adminAreaMap.put("id", adminArea.getId());
			adminAreaMap.put("name", adminArea.getName());
			adminAreaMap.put("level", adminArea.getLevel());
			adminAreaMap.put("countryCode", adminArea.getCountryCode());
			localityMap.add(adminAreaMap);
			// adminAreasData.add(adminAreaMap);
		});

		finalData.put("locality_mapper", localityMap);

		return finalData;
	}

	private Set<Long> extractAreasIds(Contact cont, Set<Long> adminAreasIds) {
		if (cont.getAddress().getTown() != null) {
			adminAreasIds.add(cont.getAddress().getTown());
		}
		if (cont.getAddress().getLocality() != null) {
			adminAreasIds.add(cont.getAddress().getLocality());
		}
		if (cont.getAddress().getCountryCode() != null) {
			adminAreasIds.add(cont.getAddress().getCountryCode());
		}
		if (cont.getAddress().getAdministrativeArea() != null) {
			adminAreasIds.add(cont.getAddress().getAdministrativeArea());
		}
		return adminAreasIds;
	}

	private List<AdministrativeAreaDto> getAdministrativeAreasData(Set<Long> adminAreasIds,
			MultiValueMap<String, String> headers) {
		logger.info("Number of admin area IDs============>: {}", adminAreasIds.size());

		headers.add("Content-Type", "application/json");

		Map<String, String> flattenedHeaders = new HashMap<>();
		headers.forEach((key, values) -> {
			flattenedHeaders.put(key, String.join(",", values));
		});

		try {

			String ids = adminAreasIds.stream()
					.map(String::valueOf)
					.collect(Collectors.joining(","));
			logger.info("Request body as a string ============>: {}", ids);

			List<AdministrativeAreaDto> administrativeAreas = administrativeAreaClient.getAdministrativeAreasByIds(ids,
					flattenedHeaders);

			logger.info(
					"Data gotten ====> {}" + administrativeAreas.toString() + " size {} " + administrativeAreas.size());

			return administrativeAreas;

		} catch (Exception e) {
			logger.error("Error occurred while fetching administrative areas: {}",
					e.getMessage());
			List<AdministrativeAreaDto> administrativeAreas = new ArrayList<>();
			return administrativeAreas;
		}

	}

	public List<ContactDto> searchContacts(HttpServletRequest request, String keyword) throws Exception{

		int orgId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");
		logger.info("The org id ==============> "+ orgId);
		List<Contact> contacts = contactRepository.findAll(ContactSpecification.matchesKeyword(keyword, orgId));

		return contacts.stream().map(
				contact -> {
					ContactDto contactDto = new ContactDto();
					contactDto.setId(contact.getId());
					contactDto.setFirstName(contact.getFirstName());
					contactDto.setSecondName(contact.getSecondName());
					contactDto.setLastName(contact.getLastName());
					contactDto.setEmail(contact.getEmail());
					contactDto.setPhone(contact.getPhone());
					contactDto.setDateOfBirth(contact.getDateOfBirth());
					contactDto.setIdNumber(contact.getIdNumber());
					// Add other fields as needed
					return contactDto;
				}).collect(Collectors.toList());
	}

}
