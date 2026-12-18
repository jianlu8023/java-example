package com.github.jianlu8023.format.config;

import com.github.jianlu8023.format.advice.exception.*;
import com.github.jianlu8023.format.advice.request.*;
import com.github.jianlu8023.format.advice.response.*;
import lombok.extern.slf4j.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.autoconfigure.web.servlet.*;
import org.springframework.context.annotation.*;

/**
 * Autoconfiguration class for format-spring-boot-starter
 * Registers exception handler, response advice, and request log advice beans
 */
@Configuration
@ConditionalOnWebApplication
@ConditionalOnClass({ExceptionAdvice.class, ResponseAdvice.class, RequestLogAdvice.class})
@AutoConfigureAfter(WebMvcAutoConfiguration.class)
@Slf4j
public class FormatAutoConfiguration {

    /**
     * Registers global exception handler bean
     *
     * @return ExceptionAdvice instance
     */
    @Bean
    @ConditionalOnMissingBean
    ExceptionAdvice globalExceptionHandler() {
        log.debug("Registering global exception handler");
        return new ExceptionAdvice();
    }

    /**
     * Registers response body advice bean for API response formatting
     *
     * @return ResponseAdvice instance
     */
    @Bean
    @ConditionalOnMissingBean
    ResponseAdvice responseBodyResultAdvice() {
        log.debug("Registering response body advice");
        return new ResponseAdvice();
    }

    /**
     * Registers request log advice bean for request logging
     *
     * @return RequestLogAdvice instance
     */
    @Bean
    @ConditionalOnMissingBean
    RequestLogAdvice requestLogAdvice() {
        log.debug("Registering request log advice");
        return new RequestLogAdvice();
    }
}