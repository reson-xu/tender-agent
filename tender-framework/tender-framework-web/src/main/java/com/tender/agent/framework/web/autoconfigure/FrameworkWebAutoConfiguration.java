package com.tender.agent.framework.web.autoconfigure;

import com.tender.agent.framework.web.aop.ApiLogAspect;
import com.tender.agent.framework.web.exception.GlobalExceptionHandler;
import com.tender.agent.framework.web.filter.RequestIdFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.DispatcherServlet;

/**
 * Registers the framework web support beans for servlet-based applications.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(DispatcherServlet.class)
public class FrameworkWebAutoConfiguration {

    /**
     * Creates the request identifier filter bean.
     *
     * @return the request identifier filter
     */
    @Bean
    @ConditionalOnMissingBean
    public RequestIdFilter requestIdFilter() {
        return new RequestIdFilter();
    }

    /**
     * Registers the request identifier filter with highest precedence.
     *
     * @param requestIdFilter the request identifier filter
     * @return the filter registration bean
     */
    @Bean
    @ConditionalOnMissingBean(name = "requestIdFilterRegistration")
    public FilterRegistrationBean<RequestIdFilter> requestIdFilterRegistration(RequestIdFilter requestIdFilter) {
        FilterRegistrationBean<RequestIdFilter> registrationBean = new FilterRegistrationBean<>(requestIdFilter);
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }

    /**
     * Creates the global exception handler bean.
     *
     * @return the exception handler
     */
    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    /**
     * Creates the API logging aspect bean.
     *
     * @return the API logging aspect
     */
    @Bean
    @ConditionalOnMissingBean
    public ApiLogAspect apiLogAspect() {
        return new ApiLogAspect();
    }
}
