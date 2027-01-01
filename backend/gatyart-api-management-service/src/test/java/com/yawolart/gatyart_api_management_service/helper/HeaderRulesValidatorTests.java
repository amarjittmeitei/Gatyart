package com.yawolart.gatyart_api_management_service.helper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.yawolart.gatyart_api_management_service.dto.HeaderRule;
import com.yawolart.gatyart_api_management_service.model.HeaderAction;
import com.yawolart.gatyart_api_management_service.model.HeaderDirection;

class HeaderRulesValidatorTests {

	@Test
	void acceptsSafeRules() {
		assertThat(HeaderRulesValidator.findProblem(null)).isNull();
		assertThat(HeaderRulesValidator.findProblem(List.of())).isNull();
		assertThat(problem(set(HeaderDirection.REQUEST, "X-Tenant", "acme"),
				set(HeaderDirection.RESPONSE, "X-Tenant", "acme"), remove("Server"))).isNull();
	}

	@Test
	void rejectsConnectionHeadersInAnyCase() {
		assertThat(problem(set(HeaderDirection.REQUEST, "hOST", "internal"))).contains("Host");
		assertThat(problem(remove("Transfer-Encoding"))).contains("Transfer-Encoding");
	}

	@Test
	void valueMustMatchAction() {
		assertThat(problem(set(HeaderDirection.REQUEST, "X-Tenant", null))).contains("SET");
		assertThat(problem(new HeaderRule(HeaderDirection.RESPONSE, HeaderAction.REMOVE, "Server", "x")))
				.contains("REMOVE");
	}

	@Test
	void rejectsTwoRulesForSameHeader() {
		assertThat(problem(remove("Server"), remove("server"))).contains("two rules");
	}

	private String problem(HeaderRule... rules) {
		return HeaderRulesValidator.findProblem(List.of(rules));
	}

	private HeaderRule set(HeaderDirection direction, String name, String value) {
		return new HeaderRule(direction, HeaderAction.SET, name, value);
	}

	private HeaderRule remove(String name) {
		return new HeaderRule(HeaderDirection.RESPONSE, HeaderAction.REMOVE, name, null);
	}

}
