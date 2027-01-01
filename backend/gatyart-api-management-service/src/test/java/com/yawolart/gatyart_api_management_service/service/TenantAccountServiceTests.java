package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.ChangePasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.RenameOrganizationRequest;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import com.yawolart.gatyart_api_management_service.model.Role;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import com.yawolart.gatyart_api_management_service.repository.RoleRepository;

/** Runs the real services against mocked repositories. Needs no database. */
class TenantAccountServiceTests {

	private static final String OLD = "the-old-password";

	private static final String NEW = "the-new-password";

	private final ManagementUserRepository users = mock(ManagementUserRepository.class);

	private final OrganizationRepository organizations = mock(OrganizationRepository.class);

	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

	private final TenantAccountService service = new TenantAccountService(users, organizations,
			new OrganizationAdminService(organizations, users, mock(RoleRepository.class), passwordEncoder),
			new OrganizationService(organizations), passwordEncoder);

	private final Organization acme = new Organization("Acme", "acme");

	private final ManagementUser admin = new ManagementUser(1L, mock(Role.class), "acme-admin",
			passwordEncoder.encode(OLD));

	@BeforeEach
	void setUp() {
		when(organizations.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(acme));
		when(organizations.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
		when(users.findByOrganizationId(1L)).thenReturn(Optional.of(admin));
	}

	@Test
	void changesPassword() {
		service.changePassword(1L, "acme-admin", new ChangePasswordRequest(OLD, NEW));

		assertThat(passwordEncoder.matches(NEW, admin.getPasswordHash())).isTrue();
	}

	@Test
	void rejectsWrongOldPassword() {
		assertRejected(HttpStatus.BAD_REQUEST,
				() -> service.changePassword(1L, "acme-admin", new ChangePasswordRequest("wrong", NEW)));

		assertThat(passwordEncoder.matches(OLD, admin.getPasswordHash())).isTrue();
	}

	@Test
	void renamesOrganizationButKeepsSlugAndStatus() {
		OrganizationResponse renamed = rename("acme-admin");

		assertThat(renamed.name()).isEqualTo("Acme India");
		assertThat(renamed.slug()).isEqualTo("acme");
		assertThat(renamed.status()).isEqualTo(OrganizationStatus.ACTIVE);
	}

	@Test
	void showsOwnOrganizationOnlyWhileActive() {
		assertThat(service.getOrganization(1L, "acme-admin").slug()).isEqualTo("acme");
		assertRejected(HttpStatus.UNAUTHORIZED, () -> service.getOrganization(1L, "previous-admin"));
	}

	@Test
	void rejectsDisabledAdmin() {
		admin.update("acme-admin", false);

		assertRejected(HttpStatus.UNAUTHORIZED, () -> rename("acme-admin"));
	}

	@Test
	void rejectsTokenOfReplacedAdmin() {
		assertRejected(HttpStatus.UNAUTHORIZED, () -> rename("previous-admin"));
	}

	@Test
	void rejectsSuspendedOrganization() {
		acme.update("Acme", OrganizationStatus.SUSPENDED);

		assertRejected(HttpStatus.UNAUTHORIZED, () -> rename("acme-admin"));
	}

	@Test
	void rejectsTokenWithoutOrganization() {
		assertRejected(HttpStatus.UNAUTHORIZED,
				() -> service.renameOrganization(null, "acme-admin", new RenameOrganizationRequest("Acme India")));
	}

	private OrganizationResponse rename(String username) {
		return service.renameOrganization(1L, username, new RenameOrganizationRequest("Acme India"));
	}

	private void assertRejected(HttpStatus expected, ThrowingCallable call) {
		assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(call)
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(expected));
	}

}
