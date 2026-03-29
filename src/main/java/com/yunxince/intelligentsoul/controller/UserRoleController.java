package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.UserRoleDTO;
import com.yunxince.intelligentsoul.query.UserRoleQuery;
import com.yunxince.intelligentsoul.service.UserRoleService;
import com.yunxince.intelligentsoul.vo.UserRoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 用户角色关联
 *
 * @author yangyi
 * @since 2025-01-11
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/user/role")
public class UserRoleController {

    private final UserRoleService userRoleService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<UserRoleVO>> queryPage(@RequestBody PageDTO<UserRoleQuery> pageDTO) {
        PageDTO<UserRoleVO> page = userRoleService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据userRoleId查询
     */
    @PostMapping(value = "/getById")
    public R<UserRoleVO> getById(@RequestParam Long id) {
        UserRoleVO result = userRoleService.getById(id);
        return R.success(result);
    }

    /**
     * 新增
     */
    @PostMapping(value = "/add")
    public R<Boolean> add(@RequestBody UserRoleDTO dto) {
        return R.success(userRoleService.add(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody UserRoleDTO dto) {
        return R.success(userRoleService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(userRoleService.removeById(id));
    }


}
