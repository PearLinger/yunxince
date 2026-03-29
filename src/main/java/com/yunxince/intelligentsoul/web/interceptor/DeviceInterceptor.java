package com.yunxince.intelligentsoul.web.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.helper.SynTokenHelper;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.utils.IpUtils;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.web.GlobalRequestConstant;
import com.yunxince.intelligentsoul.web.GlobalRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Arrays;


/**
 * 将jwt内容解析出来放到request,放到ThreadLocal涉及到销毁
 *
 * @author tangsq
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceInterceptor extends HandlerInterceptorAdapter {
    @Resource
    SynTokenHelper synTokenHelper;

    /**
     * 请求前置拦截处理：读取jwt, queryparam以及head统一设置到request里
     *
     * @param request
     * @param response
     * @param handler
     * @return boolean
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) throws Exception {
        if (true) {
            return true;
        }
        //跨域预检放行
        if (request.getMethod().toUpperCase().equals(HttpMethod.OPTIONS.name())) {
            return true;
        }

        String token = request.getHeader("Authorization"); // 假设Token放在请求头Authorization字段，可调整
        if (StrUtil.isBlank(token)) {
            throw new BizException(ResultCode.TOKEN_NULL);
        }
        return synTokenHelper.synTokenAgree(token);
    }

}
