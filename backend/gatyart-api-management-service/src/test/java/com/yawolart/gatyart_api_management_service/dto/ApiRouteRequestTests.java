package com.yawolart.gatyart_api_management_service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.yawolart.gatyart_api_management_service.helper.HttpBaseUrlValidator;

class ApiRouteRequestTests {

	private final HttpBaseUrlValidator baseUrls = new HttpBaseUrlValidator();

	@ParameterizedTest
	@ValueSource(strings = { "/", "/orders", "/v1.2/orders", "/orders/*", "/orders/**", "/**", "/orders/{id}/items" })
	void acceptsPathPatterns(String pattern) {
		assertThat(pattern).matches(ApiRouteRequest.PATH_PATTERN);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "orders", "/orders/", "//orders", "/../admin", "/a/./b", "/**/orders", "/a b",
			"/a%2fb", "/a?b", "/{1d}" })
	void rejectsPathPatterns(String pattern) {
		assertThat(pattern).doesNotMatch(ApiRouteRequest.PATH_PATTERN);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "/v1", "/v1/orders" })
	void acceptsPathPrefixes(String prefix) {
		assertThat(prefix).matches(ApiRouteRequest.PATH_PREFIX);
	}

	@ParameterizedTest
	@ValueSource(strings = { "/", "v1", "/v1/", "/..", "/v1/../admin", "/*" })
	void rejectsPathPrefixes(String prefix) {
		assertThat(prefix).doesNotMatch(ApiRouteRequest.PATH_PREFIX);
	}

	@ParameterizedTest
	@ValueSource(strings = { "http://orders:8080", "https://api.example.com" })
	void acceptsBaseUrls(String url) {
		assertThat(baseUrls.isValid(url, null)).isTrue();
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "orders:8080", "ftp://host", "file:///etc/passwd", "mailto:a@b", "http://",
			"http://host/", "http://host/v1", "http://user:pw@host", "http://host?x=1", "http://host#x",
			"http://host:99999" })
	void rejectsBaseUrls(String url) {
		assertThat(baseUrls.isValid(url, null)).isFalse();
	}

}
