package app.g_agent.contact.service;

import java.util.HashSet;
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

	public ContactGroupService(ContactGroupRepository contactGroupRepository, ContactRepository contactRepository) {
		this.contactGroupRepository = contactGroupRepository;
		this.contactRepository = contactRepository;
	}

	public ContactGroup getContactGroupById(Long id) {

		ContactGroup contactGroup = contactGroupRepository.getReferenceById(id);
		return contactGroup;
	}

	public void createContactGroup(HttpServletRequest request, ContactGroupDto contactGroupDto) throws Exception {
		ContactGroup contactGroup = new ContactGroup();
		if (contactGroupDto.getContact() != null) {
			if (!contactGroupDto.getContact().isEmpty()) {
				Set<Contact> contacts = new HashSet<>(contactRepository.findAllById(contactGroupDto.getContact()));
				contactGroup.setContact(contacts);
			}

		}

		Long orgId = contactGroupDto.getOrganizationId();
		contactGroup.setOrganizationId(orgId);
		contactGroup.setName(contactGroupDto.getName());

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

}
