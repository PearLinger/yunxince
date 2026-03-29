package com.yunxince.intelligentsoul.web.interceptor;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/14 22:23
 */
@Service
public class PassInterceptor extends HandlerInterceptorAdapter {
    @Override
    public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) throws Exception {
        // 这里可以添加登录登出的相关逻辑
        return true;
    }
}
