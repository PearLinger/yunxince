package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.RegisterClientDTO;
import com.yunxince.intelligentsoul.entity.dto.UserLoginDTO;
import com.yunxince.intelligentsoul.service.LoginService;
import com.yunxince.intelligentsoul.service.MetadataService;
import com.yunxince.intelligentsoul.service.UpperComputerRegisterService;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.vo.CheckTokenValidVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 开放接口(不需要登录)
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/6 22:55
 */
@RestController
@RequestMapping("/v1/intelligentsoul/open")
@RequiredArgsConstructor
public class OpenController {
    private final MetadataService metadataService;

    private final UpperComputerRegisterService upperComputerRegisterService;

    private final UserTokenStateService userTokenStateService;

    /**
     * 获取uid
     *
     * @return
     */
    @GetMapping("/getUid")
    public R getUid() {
        return R.success(metadataService.getUid());
    }

    /**
     * 注册接口(前端不需要)
     *
     * @param uid
     * @param request
     * @return
     */
    @GetMapping("/register")
    public R register(@RequestParam("uid") String uid,HttpServletRequest request) {
        upperComputerRegisterService.register(uid,request);
        return R.success();
    }

    /**
     * 当服务器模式有url时需要调用本地服务进行客户端注册
     */
    @PostMapping("/registerClient")
    public R registerClient(@RequestBody @Validated RegisterClientDTO registerClientDTO) {
        upperComputerRegisterService.scheduleRegister(registerClientDTO.getUrl());
        return R.success();
    }

    /**
     * 检查当前token是否有效,传递的token值用header的Authorization传递
     *
     * @return
     */
    @GetMapping("/checkTokenValid")
    public R<CheckTokenValidVO> checkTokenValid(HttpServletRequest request) {
        return R.success( userTokenStateService.checkTokenValid(request.getHeader("Authorization")));
    }
}
