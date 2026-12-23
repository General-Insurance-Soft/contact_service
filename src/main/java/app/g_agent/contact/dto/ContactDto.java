package app.g_agent.contact.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import app.g_agent.contact.commons.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class ContactDto {

	private Long id;

	@NotBlank(message = "First name is required")
	@NotNull(message = "First name is required")
	@JsonProperty("first_name")
	private String firstName;

	@JsonProperty("second_name")
	private String secondName;

	@NotBlank(message = "Last name is required")
	@NotNull(message = "Last name is required")
	@JsonProperty("last_name")
	private String lastName;

	@Enumerated(EnumType.STRING)
	@NotNull(message = "Gender is required")
	private Gender gender;

	private String email;

	@NotBlank(message = "Phone is required")
	@Pattern(regexp = "^(?:\\\\+254|0)(7|1)[0-9]{8}$", message = "Invalid  phone number. Must start with +254 or 0, followed by 7 or 1, and 8 digits.")
	private String phone;

	@JsonProperty("date_of_birth")
	private LocalDate dateOfBirth;
	private boolean dateOfBirthProvided;

	@JsonProperty("address")
	@Valid
	private AddressDto addressDto;

	@NotNull(message = "id_number is required")
	@JsonProperty("id_number")
	private String idNumber;

	@JsonProperty("id_card") // uri to id image blob/storage uri
	private String idCard;

	@JsonProperty("kra_number")
	private String kraCard;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	@JsonProperty(value = "updated_by")
	private Long updatedBy;

	@JsonProperty(value = "contact_group")
	private Set<ContactGroupDto> contactGroupDto;

	@Column(name = "is_deleted")
	private Long isDeleted;

	@Column(name = "kra_version_id")
	private String kraVersionId;

	@Column(name = "id_card_version_id")
	private String idVersionId;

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
		this.gender = gender;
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

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
		this.dateOfBirthProvided = true;
	}

	@JsonIgnore
	public boolean isDateOfBirthProvided() {
		return dateOfBirthProvided;
	}

	public AddressDto getAddressDto() {
		return addressDto;
	}

	public void setAddressDto(AddressDto addressDto) {
		this.addressDto = addressDto;
	}

	public String getIdNumber() {
		return idNumber;
	}

	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	public String getKraVersionId() {
		return kraVersionId;
	}

	public void setKraVersionId(String kraVersionId) {
		this.kraVersionId = kraVersionId;
	}

	public String getIdVersionId() {
		return idVersionId;
	}

	public void setIdVersionId(String idVersionId) {
		this.idVersionId = idVersionId;
	}

	public Set<ContactGroupDto> getContactGroupDto() {
		return contactGroupDto;
	}

	public void setContactGroupDto(Set<ContactGroupDto> contactGroupDto) {
		this.contactGroupDto = contactGroupDto;
	}

	public String getIdCard() {
		return idCard;
	}

	public void setIdCard(String idCard) {
		this.idCard = idCard;
	}

	public String getKraCard() {
		return kraCard;
	}

	public void setKraCard(String kraCard) {
		this.kraCard = kraCard;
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

	public Long getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Long updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Long getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Long isDeleted) {
		this.isDeleted = isDeleted;
	}

}
