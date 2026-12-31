package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.LoginRequest;
import com.yawolart.gatyart_api_management_service.dto.LoginResponse;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import com.yawolart.gatyart_api_management_service.model.Role;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;

/** Needs no database. */
class AuthServiceTests {

	private final SecretKey key = new SecretKeySpec(new byte[32], "HmacSHA256");

	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

	private final ManagementUserRepository users = mock(ManagementUserRepository.class);

	private final OrganizationRepository organizations = mock(OrganizationRepository.class);

	private final AuthService authService = new AuthService(users, organizations, passwordEncoder,
			new NimbusJwtEncoder(new ImmutableSecret<>(key)), Duration.ofHours(1));

	@Test
	void tenantAdminGetsSignedToken() {
		givenUser("TENANT_ADMIN", 7L, true);
		givenOrganization(new Organization("Acme", "acme"));

		LoginResponse response = authService.login(new LoginRequest("amar", "right"));

		Jwt token = NimbusJwtDecoder.withSecretKey(key).build().decode(response.accessToken());
		assertThat(token.getSubject()).isEqualTo("amar");
		assertThat(token.getClaimAsString("role")).isEqualTo("TENANT_ADMIN");
		assertThat(token.<Long>getClaim("organization_id")).isEqualTo(7L);
		assertThat(response.expiresIn()).isEqualTo(3600);
	}

	@Test
	void platformAdminHasNoOrganization() {
		givenUser("PLATFORM_ADMIN", null, true);

		LoginResponse response = authService.login(new LoginRequest("amar", "right"));

		Jwt token = NimbusJwtDecoder.withSecretKey(key).build().decode(response.accessToken());
		assertThat(token.hasClaim("organization_id")).isFalse();
		assertThat(response.organizationId()).isNull();
	}

	@Test
	void rejectsWrongPassword() {
		givenUser("PLATFORM_ADMIN", null, true);

		assertRejected("wrong");
	}

	@Test
	void rejectsDisabledUser() {
		givenUser("PLATFORM_ADMIN", null, false);

		assertRejected("right");
	}

	@Test
	void rejectsUnknownUser() {
		when(users.findByUsername("amar")).thenReturn(Optional.empty());

		assertRejected("right");
	}

	@Test
	void rejectsAdminOfSuspendedOrganization() {
		givenUser("TENANT_ADMIN", 7L, true);
		Organization acme = new Organization("Acme", "acme");
		acme.update("Acme", OrganizationStatus.SUSPENDED);
		givenOrganization(acme);

		assertRejected("right");
	}

	@Test
	void rejectsAdminOfDeletedOrganization() {
		givenUser("TENANT_ADMIN", 7L, true);
		when(organizations.findByIdAndDeletedAtIsNull(7L)).thenReturn(Optional.empty());

		assertRejected("right");
	}

	private void givenOrganization(Organization organization) {
		when(organizations.findByIdAndDeletedAtIsNull(7L)).thenReturn(Optional.of(organization));
	}

	private void assertRejected(String password) {
		assertThatThrownBy(() -> authService.login(new LoginRequest("amar", password)))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Invalid username or password");
	}

	private void givenUser(String roleName, Long organizationId, boolean enabled) {
		Role role = mock(Role.class);
		when(role.getName()).thenReturn(roleName);
		ManagementUser user = mock(ManagementUser.class);
		when(user.getUsername()).thenReturn("amar");
		when(user.getPasswordHash()).thenReturn(passwordEncoder.encode("right"));
		when(user.isEnabled()).thenReturn(enabled);
		when(user.getRole()).thenReturn(role);
		when(user.getOrganizationId()).thenReturn(organizationId);
		when(users.findByUsername("amar")).thenReturn(Optional.of(user));
	}

}
