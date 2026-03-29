package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.RoleMenu;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.RoleMenuDTO;
import com.yunxince.intelligentsoul.vo.RoleMenuVO;
import com.yunxince.intelligentsoul.query.RoleMenuQuery;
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
public interface RoleMenuService extends IService<RoleMenu> {

    PageDTO<RoleMenuVO> queryPage(PageDTO<RoleMenuQuery> pageDTO);

    List<RoleMenuVO> queryList(RoleMenuQuery query);

    RoleMenuVO getById(Long id);

    Boolean add(RoleMenuDTO dto);

    Boolean updateById(RoleMenuDTO dto);

    Boolean removeById(Long id);
}
