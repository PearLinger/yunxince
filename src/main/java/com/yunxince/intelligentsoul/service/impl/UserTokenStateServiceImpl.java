package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.dto.UserTokenStateDTO;
import com.yunxince.intelligentsoul.entity.UserTokenState;
import com.yunxince.intelligentsoul.enums.EnableEnum;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.mapper.UserTokenStateMapper;
import com.yunxince.intelligentsoul.query.UserTokenStateQuery;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.vo.CheckTokenValidVO;
import com.yunxince.intelligentsoul.vo.UserTokenStateVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserTokenStateServiceImpl extends ServiceImpl<UserTokenStateMapper,UserTokenState> implements UserTokenStateService {
    private static Integer tokenNotExsitStatus = 0;

    @Override
    public PageDTO<UserTokenStateVO> queryPage(PageDTO<UserTokenStateQuery> pageDTO) {
        Page<UserTokenState> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<UserTokenState> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page,UserTokenStateVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<UserTokenStateVO> queryList(UserTokenStateQuery query) {
        LambdaQueryWrapper<UserTokenState> lqw = getWrapper(query);
        List<UserTokenState> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,UserTokenStateVO.class,(source,target) -> setOther(target));
    }

    @Override
    public Boolean userTokenExpire(Long userId,String token) {
        if (ObjectUtil.isNull(userId) || StrUtil.isBlank(token)) {
            log.error("userTokenExpire userId:{} token:{} error",userId,token);
            if (userId == null) {
                throw new BizException((ResultCode.USER_IS_NULL));
            }
            throw new BizException(ResultCode.TOKEN_IS_NULL);
        }
        UserTokenStateDTO userTokenStateDTO = TokenHelper.getToken(userId);
        if (userTokenStateDTO != null && tokenNotExsitStatus.equals(userTokenStateDTO.getTokenStatus())) {
            throw new BizException(ResultCode.USER_LOGIN_ERROR);
        }

        if (userTokenStateDTO != null && userTokenStateDTO.getExpireTime() > System.currentTimeMillis()
                && NumberUtil.equals(userTokenStateDTO.getEnable(),EnableEnum.ENABLE.getValue())
                && token.equals(userTokenStateDTO.getToken()
        )) {
            return true;
        }

        if (userTokenStateDTO == null) {
            List<UserTokenState> list = this.list(Wrappers.<UserTokenState>lambdaQuery().eq(UserTokenState::getToken,token));
            if (CollUtil.isEmpty(list)) {
                UserTokenStateDTO userTokenStateDTOStatus = new UserTokenStateDTO();
                userTokenStateDTOStatus.setUserId(userId);
                userTokenStateDTOStatus.setTokenStatus(0);
                TokenHelper.addToken(userId,userTokenStateDTOStatus);
                throw new BizException(ResultCode.USER_LOGIN_ERROR);
            }else{
                UserTokenState userTokenState = list.get(0);
                UserTokenStateDTO userTokenStateDTOAddCache = BeanUtil.copyBeanProp(userTokenState,UserTokenStateDTO.class);
                TokenHelper.addToken(userId,userTokenStateDTOAddCache);
                if (NumberUtil.equals(userTokenStateDTOAddCache.getEnable(),EnableEnum.DISABLE.getValue())) {
                    log.error("userTokenExpire token disabled");
                    throw new BizException(ResultCode.USER_DISABLE);
                }
                return true;
            }
        }

        if (userTokenStateDTO.getExpireTime() < System.currentTimeMillis()) {
            log.error("userTokenExpire token expired");
            throw new BizException(ResultCode.TOKEN_EXPIRED);
        }

        if (NumberUtil.equals(userTokenStateDTO.getEnable(),EnableEnum.DISABLE.getValue())) {
            log.error("userTokenExpire token disabled");
            throw new BizException(ResultCode.USER_DISABLE);
        }
        if(!token.equals(userTokenStateDTO.getToken())){
            log.error("userTokenExpire token error");
            throw new BizException(ResultCode.TOKEN_NOT_EXIST);
        }
        log.warn("没有token数据");
        throw new BizException(ResultCode.TOKEN_ERROR);
    }

    public static void main(String[] args) {
        Integer a = null;
        System.out.println(NumberUtil.equals(a,EnableEnum.DISABLE.getValue()));
    }

    private void setOther(UserTokenStateVO target) {
    }


    @Override
    public CheckTokenValidVO checkTokenValid(String token) {
        CheckTokenValidVO result = new CheckTokenValidVO();

        if(StrUtil.isBlank(token))   {
            result.setValid(false);
            result.setMsg("token不能为空");
            return result;
        }
        UserTokenState userTokenState = this.getOne(Wrappers.<UserTokenState>lambdaQuery().eq(UserTokenState::getToken,token),false);
        if (ObjectUtil.isNull(userTokenState)) {
            result.setValid(false);
            result.setMsg("token不存在");
            return result;
        }
        if (userTokenState.getExpireTime() < System.currentTimeMillis()) {
            result.setValid(false);
            result.setMsg("token过期");
            return result;
        }
        if (EnableEnum.DISABLE.getValue() == userTokenState.getEnable()) {
            result.setValid(false);
            result.setMsg("用户已禁用");
            return result;
        }
        result.setValid(true);
        return result;
    }

    @Override
    public UserTokenStateVO getById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        UserTokenStateVO result = null;
        UserTokenState record = super.getById(id);
        if (record != null) {
            result = new UserTokenStateVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(UserTokenStateDTO dto) {
        valParams(dto);
        UserTokenState record = new UserTokenState();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(UserTokenStateDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        UserTokenState record = new UserTokenState();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(UserTokenStateDTO dto) {
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    private LambdaQueryWrapper<UserTokenState> getWrapper(UserTokenStateQuery query) {
        LambdaQueryWrapper<UserTokenState> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(UserTokenState::getId,query.getId());
            }
            if (query.getUserId() != null) {
                lqw.eq(UserTokenState::getUserId,query.getUserId());
            }
            if (StrUtil.isNotEmpty(query.getToken())) {
                lqw.eq(UserTokenState::getToken,query.getToken());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(UserTokenState::getCreateUserId,query.getCreateUserId());
            }
            if (query.getUpdateUserId() != null) {
                lqw.eq(UserTokenState::getUpdateUserId,query.getUpdateUserId());
            }
            if (query.getCreateTime() != null) {
                lqw.eq(UserTokenState::getCreateTime,query.getCreateTime());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(UserTokenState::getUpdateTime,query.getUpdateTime());
            }
            if (query.getEnable() != null) {
                lqw.eq(UserTokenState::getEnable,query.getEnable());
            }
            if (query.getExpireTime() != null) {
                lqw.eq(UserTokenState::getExpireTime,query.getExpireTime());
            }
        }
        lqw.orderByDesc(UserTokenState::getId);
        return lqw;
    }
}
