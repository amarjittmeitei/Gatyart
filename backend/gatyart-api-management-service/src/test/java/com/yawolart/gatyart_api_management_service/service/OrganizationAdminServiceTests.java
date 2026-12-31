package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationAdminResponse;
import com.yawolart.gatyart_api_management_service.dto.ResetPasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.model.Role;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import com.yawolart.gatyart_api_management_service.repository.RoleRepository;

/** Needs no database. */
class OrganizationAdminServiceTests {

	private static final String PASSWORD = "long-enough-password";

	private final OrganizationRepository organizations = mock(OrganizationRepository.class);

	private final ManagementUserRepository users = mock(ManagementUserRepository.class);

	private final RoleRepository roles = mock(RoleRepository.class);

	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

	private final Role tenantAdmin = mock(Role.class);

	private final OrganizationAdminService service = new OrganizationAdminService(organizations, users, roles,
			passwordEncoder);

	@BeforeEach
	void setUp() {
		when(organizations.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(new Organization("Acme", "acme")));
		when(roles.findByName("TENANT_ADMIN")).thenReturn(Optional.of(tenantAdmin));
		when(users.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
	}

	@Test
	void createsTenantAdminWithHashedPassword() {
		create(1L, PASSWORD);

		ArgumentCaptor<ManagementUser> saved = ArgumentCaptor.forClass(ManagementUser.class);
		verify(users).saveAndFlush(saved.capture());
		ManagementUser admin = saved.getValue();
		assertThat(admin.getOrganizationId()).isEqualTo(1L);
		assertThat(admin.getRole()).isSameAs(tenantAdmin);
		assertThat(admin.isEnabled()).isTrue();
		assertThat(passwordEncoder.matches(PASSWORD, admin.getPasswordHash())).isTrue();
	}

	@Test
	void rejectsUnknownOrganization() {
		assertRejected(2L, PASSWORD, HttpStatus.NOT_FOUND);
	}

	@Test
	void rejectsSecondAdmin() {
		when(users.existsByOrganizationId(1L)).thenReturn(true);

		assertRejected(1L, PASSWORD, HttpStatus.CONFLICT);
	}

	@Test
	void rejectsPasswordTooLongForBcrypt() {
		assertRejected(1L, "x".repeat(73), HttpStatus.BAD_REQUEST);
	}

	@Test
	void rejectsTakenUsername() {
		when(users.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

		assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(() -> create(1L, PASSWORD))
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void updatesUsernameAndDisables() {
		givenAdmin();

		OrganizationAdminResponse updated = service.update(1L, new UpdateOrganizationAdminRequest("new-name", false));

		assertThat(updated.username()).isEqualTo("new-name");
		assertThat(updated.enabled()).isFalse();
	}

	@Test
	void resetsPassword() {
		ManagementUser admin = givenAdmin();

		service.resetPassword(1L, new ResetPasswordRequest("another-long-password"));

		assertThat(passwordEncoder.matches("another-long-password", admin.getPasswordHash())).isTrue();
		assertThat(passwordEncoder.matches(PASSWORD, admin.getPasswordHash())).isFalse();
	}

	@Test
	void deletesAdmin() {
		ManagementUser admin = givenAdmin();

		service.delete(1L);

		verify(users).delete(admin);
	}

	@Test
	void organizationWithoutAdminIsNotFound() {
		when(users.findByOrganizationId(1L)).thenReturn(Optional.empty());

		assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(() -> service.get(1L))
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
	}

	private ManagementUser givenAdmin() {
		ManagementUser admin = new ManagementUser(1L, tenantAdmin, "acme-admin", passwordEncoder.encode(PASSWORD));
		when(users.findByOrganizationId(1L)).thenReturn(Optional.of(admin));
		return admin;
	}

	private void assertRejected(Long organizationId, String password, HttpStatus expected) {
		assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(() -> create(organizationId, password))
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(expected));
		verify(users, never()).saveAndFlush(any());
	}

	private void create(Long organizationId, String password) {
		service.create(organizationId, new CreateOrganizationAdminRequest("acme-admin", password));
	}

}
