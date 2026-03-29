package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.dto.YxcUserAddDTO;
import com.yunxince.intelligentsoul.dto.YxcUserDTO;
import com.yunxince.intelligentsoul.dto.YxcUserUpdateDTO;
import com.yunxince.intelligentsoul.entity.YxcUser;
import com.yunxince.intelligentsoul.query.YxcUserQuery;
import com.yunxince.intelligentsoul.vo.YxcUserVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-13
 */
public interface YxcUserService extends IService<YxcUser> {

    PageDTO<YxcUserVO> queryPage(PageDTO<YxcUserQuery> pageDTO);

    List<YxcUserVO> queryList(YxcUserQuery query);

    YxcUserVO getById(Long id);

    Boolean add(YxcUserDTO dto);

    Long addUser(YxcUserAddDTO dto);

    Boolean updateUser(YxcUserUpdateDTO dto);


    Boolean updateById(YxcUserDTO dto);

    Boolean removeById(Long id);

    YxcUserVO getUserByUserName(String username,String uid);

    String generateEncryptPassword(String password,String salt);

    YxcUserVO getYxcUser();
}
