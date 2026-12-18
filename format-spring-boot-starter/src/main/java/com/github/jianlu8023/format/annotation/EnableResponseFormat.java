package com.github.jianlu8023.format.annotation;

import org.springframework.web.bind.annotation.*;

import java.lang.annotation.*;

/**
 * Annotation to enable API response formatting for controller classes or methods
 * When applied, the response will be wrapped in ApiResponse format
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ResponseBody
public @interface EnableResponseFormat {
}