package com.yunxince.intelligentsoul.web;

import cn.hutool.core.collection.ListUtil;
import com.yunxince.intelligentsoul.web.interceptor.DeviceInterceptor;
import com.yunxince.intelligentsoul.web.interceptor.JwtInterceptor;
import com.yunxince.intelligentsoul.web.interceptor.PassInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author tangsq
 */
@Configuration
public class JwtInterceptorConfig implements WebMvcConfigurer {
    @Resource
    JwtInterceptor jwtInterceptor;

    @Resource
    DeviceInterceptor deviceInterceptor;

    @Resource
    PassInterceptor passInterceptor;

    private static List<String> excludePathPatterns = ListUtil.toList("/v1/intelligentsoul/login","/v1/intelligentsoul/open/**");

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(passInterceptor).addPathPatterns("/doc/**","/ws/**","/template/**");
        registry.addInterceptor(jwtInterceptor).addPathPatterns("/v1/intelligentsoul/**").excludePathPatterns(excludePathPatterns);
        registry.addInterceptor(deviceInterceptor).addPathPatterns("/v1/device/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**");
    }

}
