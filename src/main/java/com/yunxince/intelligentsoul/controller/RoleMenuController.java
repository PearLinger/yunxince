package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.RoleMenuDTO;
import com.yunxince.intelligentsoul.query.RoleMenuQuery;
import com.yunxince.intelligentsoul.service.RoleMenuService;
import com.yunxince.intelligentsoul.vo.RoleMenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 角色菜单
 *
 * @author yangyi
 * @since 2025-01-11
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/role/menu")
public class RoleMenuController {

    private final RoleMenuService roleMenuService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<RoleMenuVO>> queryPage(@RequestBody PageDTO<RoleMenuQuery> pageDTO) {
        PageDTO<RoleMenuVO> page = roleMenuService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据roleMenuId查询
     */
    @PostMapping(value = "/getById")
    public R<RoleMenuVO> getById(@RequestParam Long id) {
        RoleMenuVO result = roleMenuService.getById(id);
        return R.success(result);
    }

    /**
     * 新增
     */
    @PostMapping(value = "/add")
    public R<Boolean> add(@RequestBody RoleMenuDTO dto) {
        return R.success(roleMenuService.add(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody RoleMenuDTO dto) {
        return R.success(roleMenuService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(roleMenuService.removeById(id));
    }


}
