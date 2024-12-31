package app.g_agent.contact.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

	@Autowired
	private ContactGroupService contactGroupService;

	@PostMapping("/create")
	public ResponseEntity<?> createContactGroup(HttpServletRequest request,
			@Valid @RequestBody ContactGroupDto contactGroupDto) {
		Message message = new Message();
		logger.info("Contact group DTO from requerst 3=======>" + contactGroupDto.getOrganizationId());

		try {
			contactGroupService.createContactGroup(request, contactGroupDto);
		} catch (Exception ex) {

			message.setName("Error");
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);

		}
		message.setName("Success");
		message.setMessage("Contact Group created successfully");
		return ResponseEntity.ok(message);
	}
}
