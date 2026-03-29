package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.entity.dto.UserDTO;
import com.yunxince.intelligentsoul.entity.dto.UserLoginDTO;
import com.yunxince.intelligentsoul.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录接口
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/6 22:55
 */
@RestController
@RequestMapping("/v1/intelligentsoul/login")
@RequiredArgsConstructor
public class LoginController {
    private final LoginService loginService;
    @PostMapping
    public R login(@RequestBody UserLoginDTO dto) {
        return R.success(loginService.login(dto));
    }
}
