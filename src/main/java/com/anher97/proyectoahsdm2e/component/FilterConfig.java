package com.anher97.proyectoahsdm2e.component;

import com.anher97.proyectoahsdm2e.filter.ClearSessionCookieFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<ClearSessionCookieFilter> clearSessionCookieFilter() {
        FilterRegistrationBean<ClearSessionCookieFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new ClearSessionCookieFilter());
        registrationBean.addUrlPatterns("/swagger-ui/**");  // O las rutas que te interesen
        return registrationBean;
    }
}
