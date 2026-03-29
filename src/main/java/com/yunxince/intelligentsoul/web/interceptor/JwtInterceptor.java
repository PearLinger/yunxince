package com.yunxince.intelligentsoul.web.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.entity.dto.UserLoginDTO;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.service.LoginService;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.utils.IpUtils;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.web.GlobalRequestConstant;
import com.yunxince.intelligentsoul.web.GlobalRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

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
public class JwtInterceptor extends HandlerInterceptorAdapter{
    private final UserTokenStateService userTokenExpire;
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
        //跨域预检放行
        if (request.getRequestURI().toUpperCase().equals(HttpMethod.OPTIONS.name())) {
            return true;
        }
        // todo 同步先放行
        if (request.getRequestURI().contains("sync")) {
            log.debug("[Jwt组件] 开始处理请求,请求url:{}",request.getRequestURI());
            return true;
        }

        String token = request.getHeader("Authorization"); // 假设Token放在请求头Authorization字段，可调整
        //if (StringUtils.isEmpty(token)) {
        //    // 尝试从cookie中获取令牌信息
        //    Cookie[] cookies = request.getCookies();
        //    if (cookies != null && cookies.length > BigDecimal.ZERO.intValue()) {
        //        Cookie tokenCookie = Arrays.stream(cookies).filter(cookie -> cookie.getName().equalsIgnoreCase(GlobalRequestConstant.ACCESS_TOKEN)).findFirst().orElse(null);
        //        if (tokenCookie != null) {
        //            token = tokenCookie.getValue();
        //        }
        //    }
        //}
        if (StrUtil.isBlank(token)) {
            throw new BizException(ResultCode.TOKEN_NULL);
        }
        try {
            JWTPayload payload = JWTUtil.parseToken(token).getPayload();
            Long userId = Long.valueOf(payload.getClaim(GlobalRequestConstant.USER_ID).toString());
            String username = (String)payload.getClaim(GlobalRequestConstant.USERNAME);
            String phone = (String)payload.getClaim(GlobalRequestConstant.PHONE);
            String uid = (String)payload.getClaim(GlobalRequestConstant.UID);


            GlobalRequestDTO globalRequestParam = GlobalRequestDTO.builder()
                    .userId(userId).uid(uid).username(username).phone(phone)
                    .ip(IpUtils.getIpAddr(request))
                    .token(token)
                    .build();
            if (log.isDebugEnabled()) {
                log.debug("[Jwt组件] 全局参数信息:{}",JsonUtils.toJson(globalRequestParam));
            }
            AuthorizationDataUtil.setRequestData(globalRequestParam);
        } catch (Exception exception) {
            log.error("[Jwt组件] jwt解析错误,{}",token,exception);
            throw new BizException(ResultCode.TOKEN_PARSE_ERROR);
        }
        GlobalRequestDTO requestData = AuthorizationDataUtil.getRequestData();
        return userTokenExpire.userTokenExpire(requestData.getUserId(),token);
    }


    /**
     * 无论控制器方法执行时是否出现异常，afterCompletion方法都会执行
     *
     * @param request
     * @param response
     * @param handler
     * @param ex
     * @throws Exception
     */
    @Override
    public void afterCompletion(HttpServletRequest request,HttpServletResponse response,Object handler,Exception ex) throws Exception {
        super.afterCompletion(request,response,handler,ex);
        //清除,避免线程池复用导致数据错乱
        AuthorizationDataUtil.removeRequestData();
    }
}
