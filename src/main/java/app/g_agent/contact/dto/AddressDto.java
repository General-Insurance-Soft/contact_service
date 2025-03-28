package app.g_agent.contact.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddressDto {

	private Long id;

	private String address;

	@NotNull(message = "locality is required")
	private Long locality;

	@NotNull(message = "town is required")
	private Long town;

	@NotNull(message = "administrative_area is required")
	@JsonProperty("administrative_area")
	private Long administrativeArea;

	private String postalCode;

	@NotNull(message = "country_code is required")
	@JsonProperty("country_code")
	private Long countryCode;

	@JsonProperty("adress_metadata")
	private Set<AddressMetadataDto> addressMetadataDto;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public Long getLocality() {
		return locality;
	}

	public void setLocality(Long locality) {
		this.locality = locality;
	}

	public Long getTown() {
		return town;
	}

	public void setTown(Long town) {
		this.town = town;
	}

	public Long getAdministrativeArea() {
		return administrativeArea;
	}

	public void setAdministrativeArea(Long administrativeArea) {
		this.administrativeArea = administrativeArea;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public Long getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(Long countryCode) {
		this.countryCode = countryCode;
	}

	public Set<AddressMetadataDto> getAddressMetadataDto() {
		return addressMetadataDto;
	}

	public void setAddressMetadataDto(Set<AddressMetadataDto> addressMetadataDto) {
		this.addressMetadataDto = addressMetadataDto;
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

}
