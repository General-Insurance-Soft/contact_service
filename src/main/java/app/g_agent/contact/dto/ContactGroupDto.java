package app.g_agent.contact.dto;

import java.time.LocalDateTime;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ContactGroupDto {

	private static final Logger logger = LoggerFactory.getLogger(ContactGroupDto.class);
	private Long id;

	@NotBlank(message = "Name is required")
	@NotNull(message = "Name is required")
	private String name;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	private Set<Long> contact;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Long organizationId;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Long updatedBy;

	public Long getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Long updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public static Logger getLogger() {
		return logger;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Long getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Long organizationId) {
		logger.info("Checking Setting organizationId to: ==============>" + organizationId);
		this.organizationId = organizationId;
	}

	public Set<Long> getContact() {
		return contact;
	}

	public void setContact(Set<Long> contact) {
		this.contact = contact;
	}

}
