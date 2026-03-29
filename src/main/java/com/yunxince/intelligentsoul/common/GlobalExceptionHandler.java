package com.yunxince.intelligentsoul.common;


import com.yunxince.intelligentsoul.common.util.ResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Set;

/**
 * 全局异常处理：如果这里处理过程中再有异常是不会被拦截的只会拦截从controller出来的异常
 *
 * @author tangsq
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler(value = Exception.class)
    public void handle(Exception e) {
        log.error("system error", e);
        //返回500
        ResponseUtil.responseFail(500, ResultCode.ERROR.getCode(), ResultCode.ERROR.getMsg());
    }


    @ResponseBody
    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    public void handleMethodNotSupportedException(Exception e) {
        log.error("http method error:{}", e.getMessage());
        //返回500
        ResponseUtil.responseFail(405, ResultCode.METHOD_NOT_ALLOW.getCode(), ResultCode.METHOD_NOT_ALLOW.getMsg());
    }


    /**
     * 业务异常
     *
     * @param e
     */
    @ResponseBody
    @ExceptionHandler(value = BizException.class)
    public void handleBizException(BizException e) {
        log.error("biz error:", e);
        ResponseUtil.responseFail(400, e.getCode(), e.getMessage());
    }


    /**
     * MethodArgumentNotValidException父类是BindException
     * MethodArgumentNotValidException是针对json校验结果
     * BindException是对普通表单校验结果
     * ConstraintViolationException是对
     *
     * @param e 异常
     */
    @ResponseBody
    @ExceptionHandler(value = {BindException.class, ConstraintViolationException.class})
    public void handleValidException(Exception e) {
        log.error("argument error:{}", e.getMessage());
        StringBuilder message = new StringBuilder();
        if (e instanceof BindException) {
            BindingResult bindingResult = ((BindException) e).getBindingResult();
            if (bindingResult.hasErrors() && bindingResult.getFieldError() != null) {
                message.append(bindingResult.getFieldError().getDefaultMessage()).append(";");
            }
            ResponseUtil.responseFail(400, ResultCode.BAD_REQUEST.getCode(), message.toString());
            return;
        }

        if (e instanceof ConstraintViolationException) {
            //Controller上加@Validated,对于@RequestParam参数加@NotBlank @NotNull等抛出的异常如:@RequestParam @Min(1) Integer age
            Set<ConstraintViolation<?>> constraintViolations = ((ConstraintViolationException) e).getConstraintViolations();
            if (constraintViolations == null) {
                return;
            }
            for (ConstraintViolation<?> constraintViolation : constraintViolations) {
                constraintViolation.getMessageTemplate();
                PathImpl path = (PathImpl) constraintViolation.getPropertyPath();
                String argName = path.getLeafNode().getName();
                message.append(argName).append(constraintViolation.getMessage()).append(";");
            }
            ResponseUtil.responseFail(400, ResultCode.BAD_REQUEST.getCode(), ResultCode.BAD_REQUEST.getMsg());
        }
    }

    @ResponseBody
    @ExceptionHandler(value = {MissingServletRequestParameterException.class})
    public void handleMissParamException(Exception e) {
        ResponseUtil.responseFail(400, ResultCode.BAD_REQUEST.getCode(), e.getMessage());
    }


}

