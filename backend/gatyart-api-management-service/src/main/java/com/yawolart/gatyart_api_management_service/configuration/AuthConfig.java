package com.yawolart.gatyart_api_management_service.configuration;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class AuthConfig {

	public static final String TOKEN_ISSUER = "gatyart-api-management-service";

	/** Strength 12 matches the hashes seeded by the V3 migration. */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	public SecretKey jwtSecretKey(@Value("${gatyart.jwt.secret}") String base64Secret) {
		byte[] secret = Base64.getDecoder().decode(base64Secret.trim());
		if (secret.length < 32) {
			throw new IllegalStateException("JWT_SECRET must be at least 32 random bytes, Base64 encoded");
		}
		return new SecretKeySpec(secret, "HmacSHA256");
	}

	/** Signs the tokens handed out at login. */
	@Bean
	public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
	}

	/** Checks the signature, expiry and issuer of tokens sent with a request. */
	@Bean
	public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
				.macAlgorithm(MacAlgorithm.HS256)
				.build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(TOKEN_ISSUER));
		return decoder;
	}

}
