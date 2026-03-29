package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.UserTokenState;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.UserTokenStateDTO;
import com.yunxince.intelligentsoul.vo.CheckTokenValidVO;
import com.yunxince.intelligentsoul.vo.UserTokenStateVO;
import com.yunxince.intelligentsoul.query.UserTokenStateQuery;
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
public interface UserTokenStateService extends IService<UserTokenState> {

    PageDTO<UserTokenStateVO> queryPage(PageDTO<UserTokenStateQuery> pageDTO);

    List<UserTokenStateVO> queryList(UserTokenStateQuery query);

    UserTokenStateVO getById(Long id);

    Boolean add(UserTokenStateDTO dto);

    Boolean updateById(UserTokenStateDTO dto);

    Boolean removeById(Long id);

    Boolean userTokenExpire(Long userId,String token);

    CheckTokenValidVO checkTokenValid(String token);



}
