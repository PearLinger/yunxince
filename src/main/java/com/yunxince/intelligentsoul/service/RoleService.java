package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.dto.RoleAddDTO;
import com.yunxince.intelligentsoul.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.RoleDTO;
import com.yunxince.intelligentsoul.vo.RoleVO;
import com.yunxince.intelligentsoul.query.RoleQuery;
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
public interface RoleService extends IService<Role> {

    PageDTO<RoleVO> queryPage(PageDTO<RoleQuery> pageDTO);

    List<RoleVO> queryList(RoleQuery query);

    RoleVO getById(Long id);

    Boolean add(RoleDTO dto);

    Boolean addRole(RoleAddDTO dto);

    Boolean updateById(RoleDTO dto);

    Boolean removeById(Long id);
}
