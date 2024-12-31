package app.g_agent.contact.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import app.g_agent.contact.commons.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class ContactDto {

	private Long id;

	@NotBlank(message = "First name is required")
	@NotNull(message = "First name is required")
	private String firstName;

	private String secondName;

	@NotBlank(message = "Last name is required")
	@NotNull(message = "Last name is required")
	private String lastName;

	@NotBlank(message = "Gender is required")
	@NotNull(message = "Gender is required")
	private Gender gender;

	private String email;

	@NotBlank(message = "First name is required")
	@Pattern(regexp = "^(?:\\\\+254|0)(7|1)[0-9]{8}$", message = "Invalid  phone number. Must start with +254 or 0, followed by 7 or 1, and 8 digits.")
	private String phone;

	private AddressDto addressDto;

	private String company;

	private String jobTitle;

	private String idCard;

	private Long organizationId;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private LocalDateTime createdAt;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private LocalDateTime updatedAt;

	private ContactGroupDto contactGroupDto;

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getSecondName() {
		return secondName;
	}

	public void setSecondName(String secondName) {
		this.secondName = secondName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public void setGender(Gender gender) {

	}

	public Gender getGender() {
		return this.gender;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEmail() {
		return this.email;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getPhone() {
		return this.phone;
	}

	public void setAddress(AddressDto addressDto) {
		this.addressDto = addressDto;
	}

	public AddressDto getAddress() {
		return this.addressDto;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getCompany() {
		return this.company;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public String getJobTitle() {
		return this.jobTitle;
	}

	public String getIdCard() {
		return idCard;
	}

	public void setIdCard(String idCard) {
		this.idCard = idCard;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public ContactGroupDto getContactGroup() {
		return contactGroupDto;
	}

	public void setContactGroup(ContactGroupDto contactGroupDto) {
		this.contactGroupDto = contactGroupDto;
	}

	public Long getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Long organizationId) {
		this.organizationId = organizationId;
	}
}
