package app.g_agent.contact.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddressDto {

	private Long id;

	private String address;

	@NotBlank(message = "locality is required")
	@NotNull(message = "locality is required")
	private String locality;

	@NotBlank(message = "town is required")
	@NotNull(message = "town is required")
	private String town;

	@NotBlank(message = "administrative_area is required")
	@NotNull(message = "administrative_area is required")
	@JsonProperty("administrative_area")
	private String administrativeArea;

	private String postalCode;

	@NotBlank(message = "country_code  is required")
	@NotNull(message = "country_code is required")
	@JsonProperty("country_code")
	private String countryCode;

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

	public String getLocality() {
		return locality;
	}

	public void setLocality(String locality) {
		this.locality = locality;
	}

	public String getTown() {
		return town;
	}

	public void setTown(String town) {
		this.town = town;
	}

	public String getAdministrativeArea() {
		return administrativeArea;
	}

	public void setAdministrativeArea(String administrativeArea) {
		this.administrativeArea = administrativeArea;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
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
