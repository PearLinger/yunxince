package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.RoleAddDTO;
import com.yunxince.intelligentsoul.dto.RoleDTO;
import com.yunxince.intelligentsoul.dto.RoleUpdateDTO;
import com.yunxince.intelligentsoul.query.RoleQuery;
import com.yunxince.intelligentsoul.service.RoleService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 角色管理
 *
 * @author yangyi
 * @since 2025-01-11
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/role")
public class RoleController {

    private final RoleService roleService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<RoleVO>> queryPage(@RequestBody PageDTO<RoleQuery> pageDTO) {
        PageDTO<RoleVO> page = roleService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据主键Id查询
     */
    @PostMapping(value = "/getById")
    public R<RoleVO> getById(@RequestParam Long id) {
        RoleVO result = roleService.getById(id);
        return R.success(result);
    }

    /**
     * 新增角色
     */
    @PostMapping(value = "/add")
    public R<Boolean> add(@RequestBody RoleAddDTO dto) {
        return R.success(roleService.addRole(dto));
    }

    /**
     * 修改角色
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody RoleUpdateDTO dto) {
        return R.success(roleService.updateById(BeanUtil.copyBeanProp(dto, RoleDTO.class)));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(roleService.removeById(id));
    }


}
