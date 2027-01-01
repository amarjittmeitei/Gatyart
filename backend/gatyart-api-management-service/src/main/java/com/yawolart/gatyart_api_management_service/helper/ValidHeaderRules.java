package com.yawolart.gatyart_api_management_service.helper;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/** Checks that header rules are complete, do not contradict each other and are safe to forward. */
@Documented
@Constraint(validatedBy = HeaderRulesValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidHeaderRules {

	String message() default "contains an invalid rule";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
