package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 权限相关
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/6 23:05
 */
@RestController
@RequestMapping("/v1/intelligentsoul/permissions")
public class PermissionsController {
    @RequestMapping("/menu/list")
    public R menuList() {
        return R.success();
    }

    @RequestMapping("/role/list")
    public R roleList() {
        return R.success();
    }
}
