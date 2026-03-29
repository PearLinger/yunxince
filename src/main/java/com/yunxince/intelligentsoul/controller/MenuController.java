package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.MenuDTO;
import com.yunxince.intelligentsoul.query.MenuQuery;
import com.yunxince.intelligentsoul.service.MenuService;
import com.yunxince.intelligentsoul.vo.MenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 菜单管理
 *
 * @author yangyi
 * @since 2025-01-11
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/menu")
public class MenuController {

    private final MenuService menuService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<MenuVO>> queryPage(@RequestBody PageDTO<MenuQuery> pageDTO) {
        PageDTO<MenuVO> page = menuService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据menuId查询
     */
    @PostMapping(value = "/getById")
    public R<MenuVO> getById(@RequestParam Long id) {
        MenuVO result = menuService.getById(id);
        return R.success(result);
    }

    /**
     * 新增
     */
    @PostMapping(value = "/add")
    public R<Boolean> add(@RequestBody MenuDTO dto) {
        return R.success(menuService.add(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody MenuDTO dto) {
        return R.success(menuService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(menuService.removeById(id));
    }


}
