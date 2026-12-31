package com.yawolart.gatyart_api_management_service.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.configuration.AuthConfig;
import com.yawolart.gatyart_api_management_service.dto.LoginRequest;
import com.yawolart.gatyart_api_management_service.dto.LoginResponse;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;

@Service
public class AuthService {

	private final ManagementUserRepository users;

	private final OrganizationRepository organizations;

	private final PasswordEncoder passwordEncoder;

	private final JwtEncoder jwtEncoder;

	private final Duration tokenLifetime;

	private final String unknownUserHash;

	public AuthService(ManagementUserRepository users, OrganizationRepository organizations,
			PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, @Value("${gatyart.jwt.lifetime}") Duration tokenLifetime) {
		this.users = users;
		this.organizations = organizations;
		this.passwordEncoder = passwordEncoder;
		this.jwtEncoder = jwtEncoder;
		this.tokenLifetime = tokenLifetime;
		this.unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	public LoginResponse login(LoginRequest request) {
		ManagementUser user = users.findByUsername(request.username()).orElse(null);

		// Always check a hash, so response time does not reveal which usernames exist
		String hash = user != null ? user.getPasswordHash() : unknownUserHash;
		boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

		if (user == null || !passwordMatches || !user.isEnabled() || !isOrganizationActive(user)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		}
		String role = user.getRole().getName();
		return new LoginResponse(createToken(user, role), "Bearer", tokenLifetime.toSeconds(), user.getUsername(),
				role, user.getOrganizationId());
	}

	/** Platform accounts have no organization, so there is nothing to check for them. */
	private boolean isOrganizationActive(ManagementUser user) {
		return user.getOrganizationId() == null
				|| organizations.findByIdAndDeletedAtIsNull(user.getOrganizationId())
						.filter(organization -> organization.getStatus() == OrganizationStatus.ACTIVE)
						.isPresent();
	}

	private String createToken(ManagementUser user, String role) {
		Instant now = Instant.now();
		JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
				.issuer(AuthConfig.TOKEN_ISSUER)
				.subject(user.getUsername())
				.issuedAt(now)
				.expiresAt(now.plus(tokenLifetime))
				.claim("role", role);
		if (user.getOrganizationId() != null) {
			claims.claim("organization_id", user.getOrganizationId());
		}
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
	}

}
