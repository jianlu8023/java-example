package com.github.jianlu8023.format.annotation;


import java.lang.annotation.*;

/**
 * Annotation to enable request logging for controller methods
 * When applied, request and response information will be logged with execution time
 */
@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface EnableRequestLog {
}