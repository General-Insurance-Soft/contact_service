package app.g_agent.contact.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import app.g_agent.contact.dto.ContactGroupDto;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.model.ContactGroup;
import app.g_agent.contact.repository.ContactGroupRepository;
import app.g_agent.contact.repository.ContactRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class ContactGroupService {

	private static final Logger logger = LoggerFactory.getLogger(ContactGroupService.class);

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

	public List<ContactGroup> getContactGroupByOrganizationId(HttpServletRequest request) throws Exception {

		Optional<List<ContactGroup>> contactGroup = contactGroupRepository.getContactGroupByOrganizationId(
				Long.valueOf((int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id")));
		if (contactGroup.isPresent()) {
			return contactGroup.get();
		} else {
			throw new Exception("The Contact group does not exist");
		}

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
		ContactGroup contactGroup = this.getContactGroupById(id);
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

	}

	public void deleteContactGroup(Long id) throws Exception {

		logger.info("Delete contact group id ===============> " + id);

		contactGroupRepository.deleteById(id);

	}

}
