package com.campusconnect.security;

import java.lang.annotation.*;

/**
 * Custom annotation to inject the current authenticated user
 * into controller method parameters.
 */
@Target({ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}
