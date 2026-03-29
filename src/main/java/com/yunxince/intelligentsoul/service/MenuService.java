package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.Menu;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.MenuDTO;
import com.yunxince.intelligentsoul.vo.MenuVO;
import com.yunxince.intelligentsoul.query.MenuQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
public interface MenuService extends IService<Menu> {

    PageDTO<MenuVO> queryPage(PageDTO<MenuQuery> pageDTO);

    List<MenuVO> queryList(MenuQuery query);

    MenuVO getById(Long id);

    Boolean add(MenuDTO dto);

    Boolean updateById(MenuDTO dto);

    Boolean removeById(Long id);
}
