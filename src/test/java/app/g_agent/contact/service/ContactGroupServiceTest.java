package app.g_agent.contact.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import app.g_agent.contact.dto.ContactGroupDto;
import app.g_agent.contact.model.Contact;
import app.g_agent.contact.model.ContactGroup;
import app.g_agent.contact.repository.ContactGroupRepository;
import app.g_agent.contact.repository.ContactRepository;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class ContactGroupServiceTest {

	@Mock
	private ContactGroupRepository contactGroupRepository;
	@Mock
	private ContactRepository contactRepository;
	@Mock
	private JwtService jwtService;
	@Mock
	private HttpServletRequest request;

	private ContactGroupService service;

	@BeforeEach
	void setUp() throws Exception {
		service = new ContactGroupService(contactGroupRepository, contactRepository, jwtService);
		when(jwtService.getJWT(request)).thenReturn("token");
		when(jwtService.getTokenValue("token", "organization-id")).thenReturn(7);
	}

	@Test
	void savesSelectedContactsAsGroupMembers() throws Exception {
		when(jwtService.getTokenValue("token", "user-id")).thenReturn(5);
		Contact contact = new Contact();
		contact.setId(11L);
		when(contactRepository.findByIdsAndOrganizationId(anyList(), eq(7L))).thenReturn(List.of(contact));

		ContactGroupDto input = new ContactGroupDto();
		input.setName("Active policy customers");
		input.setContact(Set.of(11L));

		service.createContactGroup(request, input);

		ContactGroup savedGroup = contactGroupRepositoryArgument();
		assertEquals(7L, savedGroup.getOrganizationId());
		assertTrue(contact.getContactGroup().contains(savedGroup));
		verify(contactRepository).saveAll(Set.of(contact));
	}

	@Test
	void rejectsContactsOutsideTheCurrentOrganization() {
		when(contactRepository.findByIdsAndOrganizationId(anyList(), eq(7L))).thenReturn(List.of());
		ContactGroupDto input = new ContactGroupDto();
		input.setName("Other organization's contact");
		input.setContact(Set.of(99L));

		assertThrows(Exception.class, () -> service.createContactGroup(request, input));
		verify(contactGroupRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void updatesGroupMembersFromSelectedContactIds() throws Exception {
		when(jwtService.getTokenValue("token", "user-id")).thenReturn(5);
		Contact previousContact = new Contact();
		previousContact.setId(11L);
		Contact selectedContact = new Contact();
		selectedContact.setId(22L);
		ContactGroup group = new ContactGroup();
		group.setId(13L);
		group.getContact().add(previousContact);
		previousContact.getContactGroup().add(group);
		when(contactGroupRepository.findByIdAndOrganizationId(13L, 7)).thenReturn(Optional.of(group));
		when(contactRepository.findByIdsAndOrganizationId(List.of(22L), 7L)).thenReturn(List.of(selectedContact));

		ContactGroupDto input = new ContactGroupDto();
		input.setName("Updated group");
		input.setContact(Set.of(22L));

		service.updateContactGroup(request, input, 13L);

		assertTrue(previousContact.getContactGroup().isEmpty());
		assertTrue(selectedContact.getContactGroup().contains(group));
		assertEquals(Set.of(selectedContact), group.getContact());
		verify(contactRepository).saveAll(Set.of(previousContact, selectedContact));
	}

	@Test
	void removesGroupMembershipsBeforeDeletingContactGroup() throws Exception {
		Contact contact = new Contact();
		contact.setId(11L);
		ContactGroup group = new ContactGroup();
		group.setId(13L);
		group.setOrganizationId(7L);
		contact.getContactGroup().add(group);
		group.setContact(Set.of(contact));
		when(contactGroupRepository.findByIdAndOrganizationIdWithContacts(13L, 7L))
				.thenReturn(Optional.of(group));

		service.deleteContactGroup(request, 13L);

		assertTrue(contact.getContactGroup().isEmpty());
		verify(contactRepository).saveAllAndFlush(Set.of(contact));
		verify(contactGroupRepository).delete(group);
	}

	private ContactGroup contactGroupRepositoryArgument() {
		org.mockito.ArgumentCaptor<ContactGroup> captor = org.mockito.ArgumentCaptor.forClass(ContactGroup.class);
		verify(contactGroupRepository).save(captor.capture());
		return captor.getValue();
	}
}
