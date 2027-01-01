package com.yawolart.gatyart_api_management_service.helper;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.yawolart.gatyart_api_management_service.dto.HeaderRule;
import com.yawolart.gatyart_api_management_service.model.HeaderAction;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class HeaderRulesValidator implements ConstraintValidator<ValidHeaderRules, List<HeaderRule>> {

	/** These control the connection itself, so changing them can break or smuggle requests. */
	private static final Set<String> RESERVED = Set.of("host", "content-length", "transfer-encoding", "connection",
			"keep-alive", "proxy-connection", "proxy-authenticate", "proxy-authorization", "te", "trailer", "upgrade");

	@Override
	public boolean isValid(List<HeaderRule> rules, ConstraintValidatorContext context) {
		String problem = findProblem(rules);
		if (problem == null) {
			return true;
		}
		// Keep these messages fixed: the validator evaluates expressions in them, so user input is not safe here
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(problem).addConstraintViolation();
		return false;
	}

	/** Returns null when the rules are fine. */
	static String findProblem(List<HeaderRule> rules) {
		if (rules == null) {
			return null;
		}
		Set<String> seen = new HashSet<>();
		for (HeaderRule rule : rules) {
			if (rule == null || rule.direction() == null || rule.action() == null || rule.name() == null) {
				continue; // @NotNull reports these
			}
			String name = rule.name().toLowerCase(Locale.ROOT);
			if (RESERVED.contains(name)) {
				return "must not change Host, Content-Length, Transfer-Encoding or other connection headers";
			}
			if (rule.action() == HeaderAction.SET && rule.value() == null) {
				return "needs a value for every SET rule";
			}
			if (rule.action() == HeaderAction.REMOVE && rule.value() != null) {
				return "must not have a value for a REMOVE rule";
			}
			if (!seen.add(rule.direction() + " " + name)) {
				return "must not have two rules for the same header and direction";
			}
		}
		return null;
	}

}
