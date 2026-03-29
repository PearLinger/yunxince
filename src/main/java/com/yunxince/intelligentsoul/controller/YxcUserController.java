package com.yunxince.intelligentsoul.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.dto.YxcUserAddDTO;
import com.yunxince.intelligentsoul.dto.YxcUserUpdateDTO;
import com.yunxince.intelligentsoul.service.YxcUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yunxince.intelligentsoul.dto.YxcUserDTO;
import com.yunxince.intelligentsoul.vo.YxcUserVO;
import com.yunxince.intelligentsoul.query.YxcUserQuery;


/**
 * 用户管理
 * @author yangyi
 * @since 2025-01-13
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/yxc/user")
public class YxcUserController {

    private final YxcUserService yxcUserService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<YxcUserVO>> queryPage(@RequestBody PageDTO<YxcUserQuery> pageDTO) {
        PageDTO<YxcUserVO> page = yxcUserService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据yxcUserId查询
     */
    @PostMapping(value = "/getById")
    public R<YxcUserVO> getById(@RequestParam Long id) {
        YxcUserVO result = yxcUserService.getById(id);
        return R.success(result);
    }

    /**
     * 获取登录人信息
     */
    @GetMapping(value = "/getYxcUser")
    public R<YxcUserVO> getYxcUser() {
        YxcUserVO result = yxcUserService.getYxcUser();
        return R.success(result);
    }

    /**
     * 新增用户
     */
    @PostMapping(value = "/add")
    public R<Long> add(@RequestBody YxcUserAddDTO dto) {
        return R.success(yxcUserService.addUser(dto));
    }

    /**
     * 修改用户
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody YxcUserUpdateDTO dto) {
        return R.success(yxcUserService.updateUser(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(yxcUserService.removeById(id));
    }


}
