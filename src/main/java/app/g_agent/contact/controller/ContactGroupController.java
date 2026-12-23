package app.g_agent.contact.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.g_agent.contact.commons.Message;
import app.g_agent.contact.dto.ContactGroupDto;
import app.g_agent.contact.service.ContactGroupService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contact-group")
@Validated
public class ContactGroupController {

	private static final Logger logger = LoggerFactory.getLogger(ContactGroupController.class);

	private ContactGroupService contactGroupService;

	public ContactGroupController(ContactGroupService contactGroupService) {
		this.contactGroupService = contactGroupService;
	}

	@PostMapping("/create")
	public ResponseEntity<?> createContactGroup(HttpServletRequest request,
			@Valid @RequestBody ContactGroupDto contactGroupDto) {
		Message message = new Message();
		logger.info("Contact group DTO from requerst 3=======>" + contactGroupDto.getOrganizationId());

		try {
			contactGroupService.createContactGroup(request, contactGroupDto);
		} catch (Exception ex) {

			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);

		}
		message.setMessage("Contact Group created successfully");
		return ResponseEntity.ok(message);
	}

	@PutMapping("/update")
	public ResponseEntity<?> updateContactGroup(HttpServletRequest request,
			@RequestBody ContactGroupDto contactGroupDto, @RequestParam Long id) {
		Message message = new Message();
		logger.info("Update contact group DTO from requerst 3=======>" + id);

		try {
			contactGroupService.updateContactGroup(request, contactGroupDto, id);
		} catch (Exception ex) {

			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);

		}
		message.setMessage("Contact Group updated successfully");
		return ResponseEntity.ok(message);
	}

	@DeleteMapping("/delete")
	public ResponseEntity<?> deleteContactGroup(HttpServletRequest request, @RequestParam Long id) {
		Message message = new Message();
		logger.info("Delete contact group======>" + id);

		try {
			contactGroupService.deleteContactGroup(request, id);
		} catch (Exception ex) {

			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);

		}
		message.setMessage("Contact Group deleted successfully");
		return ResponseEntity.ok(message);
	}

	@GetMapping("/get")
	public ResponseEntity<?> getContactGroup(HttpServletRequest request, @RequestParam Long id) {

		try {
			return ResponseEntity.ok(contactGroupService.getContactGroupById(id));
		} catch (Exception ex) {
			Message message = new Message();
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);

		}
	}

	@GetMapping("/get-contact-ids")
	public ResponseEntity<?> getContactGroupContactIds(HttpServletRequest request, @RequestParam Long id) {
		try {
			return ResponseEntity.ok(contactGroupService.getContactIdsForGroup(request, id));
		} catch (Exception ex) {
			Message message = new Message();
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);
		}
	}

	@GetMapping("/getbyorg")
	public ResponseEntity<?> getContactGroupByOrganization(HttpServletRequest request, @RequestParam Long id) {

		try {
			return ResponseEntity.ok(contactGroupService.getContactGroupByOrganizationId(id));
		} catch (Exception ex) {
			Message message = new Message();
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);

		}

	}

	@GetMapping("/get-list")
	public ResponseEntity<?> getContactGroupByOrganization(HttpServletRequest request,
			@RequestHeader MultiValueMap<String, String> headers,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		try {
			return ResponseEntity.ok(contactGroupService.getContactGroupByOrganizationId(request, headers, page, size));
		} catch (Exception ex) {
			Message message = new Message();
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);

		}

	}

}
