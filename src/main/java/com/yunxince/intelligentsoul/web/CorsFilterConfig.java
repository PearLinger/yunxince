package com.yunxince.intelligentsoul.web;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * das 跨域配置
 *
 * @author tangsq
 */
@Configuration
public class CorsFilterConfig {
    @Bean
    public CorsFilter dasCorsFilter() {
        return new CorsFilter();
    }

    @Bean("corsFilterBean")
    public FilterRegistrationBean requestCachingFilterRegistration(CorsFilter corsFilter) {
        FilterRegistrationBean bean = new FilterRegistrationBean(corsFilter);
        //保证最高优先级
        bean.setOrder(0);
        return bean;
    }
}
