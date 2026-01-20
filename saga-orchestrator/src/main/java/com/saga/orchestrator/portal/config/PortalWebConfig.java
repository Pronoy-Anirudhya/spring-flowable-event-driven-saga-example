package com.saga.orchestrator.portal.config;

import com.saga.orchestrator.portal.security.UserContextFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class PortalWebConfig {

    private final UserContextFilter userContextFilter;

    @Bean
    public FilterRegistrationBean<UserContextFilter> userContextFilterRegistration() {
        FilterRegistrationBean<UserContextFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(userContextFilter);
        registration.addUrlPatterns("/api/portal/*");
        registration.setName("userContextFilter");
        registration.setOrder(1);
        return registration;
    }
}