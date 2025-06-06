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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.data.domain.Page;

import app.g_agent.contact.dto.ContactGroupDto;
import app.g_agent.contact.dto.UserDto;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.model.ContactGroup;
import app.g_agent.contact.repository.ContactGroupRepository;
import app.g_agent.contact.repository.ContactRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class ContactGroupService {

	private static final Logger logger = LoggerFactory.getLogger(ContactGroupService.class);

	@Autowired
	RemoteContactService remoteContactService;

	private ContactGroupRepository contactGroupRepository;
	private ContactRepository contactRepository;
	private JwtService jwtService;

	public ContactGroupService(ContactGroupRepository contactGroupRepository, ContactRepository contactRepository,
			JwtService jwtService) {
		this.contactGroupRepository = contactGroupRepository;
		this.contactRepository = contactRepository;
		this.jwtService = jwtService;

	}

	public ContactGroup getContactGroupById(Long id) throws Exception {

		Optional<ContactGroup> contactGroup = contactGroupRepository.getContactGroupById(id);
		if (contactGroup.isPresent()) {
			return contactGroup.get();
		} else {
			throw new Exception("The Contact group does not exist");
		}

	}

	public List<ContactGroup> getContactGroupByOrganizationId(Long organizationId) throws Exception {

		Optional<List<ContactGroup>> contactGroup = contactGroupRepository
				.getContactGroupByOrganizationId(organizationId);
		if (contactGroup.isPresent()) {
			return contactGroup.get();
		} else {
			throw new Exception("The Contact group does not exist");
		}

	}

	public Map<String, Object> getContactGroupByOrganizationId(HttpServletRequest request,
			MultiValueMap<String, String> headers, int page, int size)
			throws Exception {

		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

		List<Object[]> contactGroup = contactGroupRepository.findAllWithContactCount(pageable,
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));

		Set<Long> updatedByUsers = new HashSet<Long>();

		List<Map<String, Object>> responseRows = new ArrayList<>();

		for (Object[] row : contactGroup) {
			Map<String, Object> rowData = new HashMap();
			ContactGroup group = (ContactGroup) row[0];
			Long contactCount = (Long) row[1];

			// [{"id":1,"name":"dfd","createdAt":"2025-06-05T17:04:32.379088","updatedAt":"2025-06-05T17:04:32.379088","organizationId":2,"updatedBy":2},0]
			rowData.put("id", group.getId());
			rowData.put("name", group.getName());
			rowData.put("createdAt", group.getCreatedAt());
			rowData.put("updatedAt", group.getUpdatedAt());
			rowData.put("organizationId", group.getOrganizationId());
			rowData.put("updatedBy", group.getUpdatedBy());
			rowData.put("contactCount", contactCount);

			updatedByUsers.add(group.getUpdatedBy());

			responseRows.add(rowData);
		}

		List<UserDto> updatedByUsersData = remoteContactService.getUpdatedByData(updatedByUsers, headers);

		Map<String, Object> responseRapper = new HashMap<>();

		responseRapper.put("data", responseRows);
		responseRapper.put("updatedByUsers", updatedByUsersData);

		return responseRapper;

	}

	public void createContactGroup(HttpServletRequest request, ContactGroupDto contactGroupDto) throws Exception {
		ContactGroup contactGroup = new ContactGroup();
		if (contactGroupDto.getContact() != null) {
			if (!contactGroupDto.getContact().isEmpty()) {
				Set<Contact> contacts = new HashSet<>(contactRepository.findAllById(contactGroupDto.getContact()));
				contactGroup.setContact(contacts);
			}

		}

		contactGroup.setName(contactGroupDto.getName());
		logger.info("Value extracted from jwt for user-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));

		logger.info("Value extracted from jwt for organization-id ===============> "
				+ jwtService.getTokenValue(jwtService.getJWT(request), "organization-id"));

		int userId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "user-id");
		int organizationId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");
		contactGroup.setUpdatedBy(Long.valueOf(userId));
		contactGroup.setOrganizationId(Long.valueOf(organizationId));

		try {
			contactGroupRepository.save(contactGroup);
		} catch (DataIntegrityViolationException ex) {
			if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
				logger.info("Role error ==========> id: " + ex.getMessage());
				throw new Exception("This contact group already exists.");
			}
			throw ex; // Rethrow if not related to constraint violation
		}

	}

	public void updateContactGroup(HttpServletRequest request, ContactGroupDto contactGroupDto, Long id)
			throws Exception {

		int organizationId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");

		Optional<ContactGroup> contactGroupOpt = contactGroupRepository.findByIdAndOrganizationId(id, organizationId);

		if (contactGroupOpt.isPresent()) {
			ContactGroup contactGroup = contactGroupOpt.get();
			if (contactGroupDto.getContact() != null) {
				if (!contactGroupDto.getContact().isEmpty()) {
					Set<Contact> contacts = new HashSet<>(contactRepository.findAllById(contactGroupDto.getContact()));
					contactGroup.setContact(contacts);
				}

			}

			if (contactGroupDto.getName() != null) {
				if (contactGroupDto.getName().trim().replaceAll("\\s", "") != "") {
					contactGroup.setName(contactGroupDto.getName());
				}

			}
			logger.info("Valuew extracted from jwt for user-id ===============> "
					+ jwtService.getTokenValue(jwtService.getJWT(request), "user-id"));
			int userId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "user-id");
			contactGroup.setUpdatedBy(Long.valueOf(userId));

			try {
				contactGroupRepository.save(contactGroup);
			} catch (DataIntegrityViolationException ex) {
				if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
					logger.info("Role error ==========> id: " + ex.getMessage());
					throw new Exception("This contact group already exists.");
				}
				throw ex; // Rethrow if not related to constraint violation
			}
		} else {
			throw new Exception("The contact cannot be found");
		}

	}

	public void deleteContactGroup(HttpServletRequest request, Long id) throws Exception {

		logger.info("Delete contact group  =======>");
		int organizationId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");

		Optional<ContactGroup> contactGroupOpt = contactGroupRepository.findByIdAndOrganizationId(id, organizationId);

		if (contactGroupOpt.isPresent()) {
			ContactGroup contactGroup = contactGroupOpt.get();
			contactGroupRepository.delete(contactGroup);
		} else {
			throw new Exception("The contact group cannot be found");
		}

	}

}
