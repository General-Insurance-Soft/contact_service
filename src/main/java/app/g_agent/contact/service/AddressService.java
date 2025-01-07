package app.g_agent.contact.service;

import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.g_agent.contact.dto.AddressDto;
import app.g_agent.contact.model.Address;
import app.g_agent.contact.model.AddressMetadata;
import app.g_agent.contact.repository.AddressRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class AddressService {

	private static final Logger logger = LoggerFactory.getLogger(AddressService.class);

	private AddressRepository addressRepository;

	public AddressService(AddressRepository addressRepository) {
		this.addressRepository = addressRepository;

	}

	public Address getAddressById(Long id) throws Exception {
		Address address = addressRepository.getReferenceById(id);
		return address;
	}

	public void createAddress(AddressDto addressDto) {

		Address adress = new Address();

		if (addressDto.getAddressMetadataDto() != null) {
			Set<AddressMetadata> addressMetadata = new HashSet<>();
			addressDto.getAddressMetadataDto().forEach(metadata -> {
				AddressMetadata meta = new AddressMetadata();
				meta.setName(metadata.getName());
				meta.setValue(metadata.getValue());
				meta.setValueType(metadata.getValueType());
				addressMetadata.add(meta);
			});
			adress.setAddressMetadata(addressMetadata);
		}

		adress.setAddress(addressDto.getAddress());
		adress.setAdministrativeArea(addressDto.getAdministrativeArea());
		adress.setCountryCode(addressDto.getCountryCode());
		adress.setLocality(addressDto.getLocality());
		adress.setPostalCode(addressDto.getPostalCode());
		adress.setTown(addressDto.getTown());

		addressRepository.save(adress);
	}

	public void createAddress(Address address) {

		addressRepository.save(address);
	}

	public void updateAddress(Address address) {

		addressRepository.save(address);
	}

}
