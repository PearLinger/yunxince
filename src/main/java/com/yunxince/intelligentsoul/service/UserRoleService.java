package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.UserRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.UserRoleDTO;
import com.yunxince.intelligentsoul.vo.UserRoleVO;
import com.yunxince.intelligentsoul.query.UserRoleQuery;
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
public interface UserRoleService extends IService<UserRole> {

    PageDTO<UserRoleVO> queryPage(PageDTO<UserRoleQuery> pageDTO);

    List<UserRoleVO> queryList(UserRoleQuery query);

    UserRoleVO getById(Long id);

    Boolean add(UserRoleDTO dto);

    Boolean updateById(UserRoleDTO dto);

    Boolean removeById(Long id);

    List<UserRole> getUserRoleVOByUserId(Long userId);
}
