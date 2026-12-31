package com.yawolart.gatyart_api_management_service.helper;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/** Accepts only scheme, host and optional port, such as https://orders.example.com:8443. */
@Documented
@Constraint(validatedBy = HttpBaseUrlValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface HttpBaseUrl {

	String message() default "must be an http or https address with a host and optional port, and nothing after it";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
