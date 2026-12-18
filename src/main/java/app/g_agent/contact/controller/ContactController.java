package app.g_agent.contact.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import app.g_agent.contact.commons.Message;
import app.g_agent.contact.dto.ContactDto;
import app.g_agent.contact.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
//import ContactSaveResponse from app.g_agent.contact.dto.ContactSaveResponse;
import app.g_agent.contact.dto.ContactSaveResponse;
import app.g_agent.contact.dto.ContactSearchRequest;
import app.g_agent.contact.dto.UserDto;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.repository.ContactSpecification;

@RestController
@RequestMapping("/api/v1/contact")
@Validated
public class ContactController {

	private static final Logger logger = LoggerFactory.getLogger(ContactController.class);

	@Autowired
	ContactService contactService;

	@PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> createContactJson(HttpServletRequest request, @Valid @RequestBody ContactDto contactDto) {
		Message message = new Message();
		try {
			ContactSaveResponse response = contactService.createContact(request, contactDto, null);
			return new ResponseEntity<>(response, HttpStatus.CREATED);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}
	}

	@PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> createContact(HttpServletRequest request,
			@RequestPart("data") @Valid ContactDto contactDto,
			@RequestPart(value = "files", required = false) List<MultipartFile> files) {
		Message message = new Message();
		try {
			logger.info("Calling createcontact service===============> ");
			ContactSaveResponse response = contactService.createContact(request, contactDto, files);
			return new ResponseEntity<>(response, HttpStatus.CREATED);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}
	}

	@PutMapping(value = "/update", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> updateContactJson(HttpServletRequest request, @Valid @RequestBody ContactDto contactDto,
			@RequestParam Long id) {
		Message message = new Message();
		try {
			contactService.updateContact(request, contactDto, id, null);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}
		message.setMessage("Contact updated successfully");
		return ResponseEntity.ok(message);
	}

	@PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateContact(HttpServletRequest request,
			@RequestPart("data") @Valid ContactDto contactDto,
			@RequestPart(value = "files", required = false) List<MultipartFile> files,
			@RequestParam Long id) {
		Message message = new Message();
		try {
			contactService.updateContact(request, contactDto, id, files);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}
		message.setMessage("Contact updated successfully");
		return ResponseEntity.ok(message);
	}

	@DeleteMapping("/delete")
	public ResponseEntity<?> deleteContact(HttpServletRequest request, @RequestParam Long id) {
		Message message = new Message();

		try {
			contactService.deleteContact(request, id);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);
		}
		message.setMessage("Contact deleted successfully");
		return ResponseEntity.ok(message);
	}

	@GetMapping("/get")
	public ResponseEntity<?> getContact(HttpServletRequest request, @RequestParam Long id) {
		Message message = new Message();
		try {
			return ResponseEntity.ok(contactService.getContact(request, id));
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}

	}

	@DeleteMapping("/{id}/documents/{fileField}")
	public ResponseEntity<?> deleteContactFile(HttpServletRequest request, @PathVariable Long id,
			@PathVariable String fileField) {
		Message message = new Message();
		try {
			contactService.deleteContactFile(request, id, fileField);
			message.setMessage("Contact document deleted successfully");
			return ResponseEntity.ok(message);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(403).body(message);
		}
	}

	@GetMapping("/get-contacts")
	public ResponseEntity<?> getContact(
			HttpServletRequest request,
			@RequestHeader MultiValueMap<String, String> headers,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		Message message = new Message();
		try {
			return ResponseEntity.ok(contactService.getContact(request, headers, page, size));
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}

	}

	@GetMapping("/get-contacts-by-ids")
	public ResponseEntity<?> getContactsByIds(HttpServletRequest request,
			@RequestHeader MultiValueMap<String, String> headers,
			@RequestParam String contactIds) {
		Message message = new Message();
		try {
			logger.info("Fetching all contactIds  of size {} ========> " + contactIds);
			List<Long> ids = Arrays.stream(contactIds.split(","))
					.map(String::trim)
					.map(Long::parseLong)
					.toList();
			if (ids.size() > 100) {
				throw new Exception("You can only fetch 100 list at a time");
			}
			Map<String, Object> contacts = contactService.getContactsByIds(request, headers, ids);
			return ResponseEntity.ok(contacts);
		} catch (Exception ex) {
			message.setMessage(ex.getMessage());
			return ResponseEntity.status(501).body(message);
		}
	}

	@PostMapping("/search")
	public ResponseEntity<List<ContactDto>> searchContacts(HttpServletRequest request,
			@RequestHeader MultiValueMap<String, String> headers,
			@RequestParam(required = false) String keyword) {
		List<ContactDto> results = new ArrayList<>();
		try {
			results = contactService.searchContacts(request, keyword);
		} catch (Exception e) {
			logger.info("Error searching contacts " + e.getMessage());
		}
		return ResponseEntity.ok(results);
	}
}
