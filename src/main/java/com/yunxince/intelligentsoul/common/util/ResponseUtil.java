package com.yunxince.intelligentsoul.common.util;

import com.yunxince.intelligentsoul.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
public class ResponseUtil {

    /**
     * response 返回
     *
     * @param httpStatus
     * @param code
     * @param msg
     */
    public static <T> void responseFail(Integer httpStatus, Integer code, String msg) {
        HttpServletResponse response = getResponse();
        response.setStatus(httpStatus);
        response.setContentType("application/json;charset=utf-8");
        try {
            R<?> r = R.build(code, msg, null);
            response.getWriter().print(JsonUtils.toJson(r));
        } catch (IOException e) {
            log.error("An error occurred with the returned data:", e);
        }
    }


    /**
     * 获取当前response
     */
    private static HttpServletResponse getResponse() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert requestAttributes != null;
        return requestAttributes.getResponse();
    }

}
