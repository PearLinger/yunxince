package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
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
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.YxcUserAddDTO;
import com.yunxince.intelligentsoul.dto.YxcUserDTO;
import com.yunxince.intelligentsoul.dto.YxcUserUpdateDTO;
import com.yunxince.intelligentsoul.entity.UserTokenState;
import com.yunxince.intelligentsoul.entity.YxcUser;
import com.yunxince.intelligentsoul.enums.AuthEnum;
import com.yunxince.intelligentsoul.enums.EnableEnum;
import com.yunxince.intelligentsoul.helper.TokenHelper;
import com.yunxince.intelligentsoul.mapper.YxcUserMapper;
import com.yunxince.intelligentsoul.query.YxcUserQuery;
import com.yunxince.intelligentsoul.service.UserTokenStateService;
import com.yunxince.intelligentsoul.service.YxcUserService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.RandomUtil;
import com.yunxince.intelligentsoul.vo.YxcUserVO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.web.GlobalRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.List;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YxcUserServiceImpl extends ServiceImpl<YxcUserMapper,YxcUser> implements YxcUserService {
    @Resource
    UserTokenStateService userTokenStateService;

    @Override
    public PageDTO<YxcUserVO> queryPage(PageDTO<YxcUserQuery> pageDTO) {
        Page<YxcUser> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<YxcUser> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page,YxcUserVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<YxcUserVO> queryList(YxcUserQuery query) {
        LambdaQueryWrapper<YxcUser> lqw = getWrapper(query);
        List<YxcUser> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,YxcUserVO.class,(source,target) -> setOther(target));
    }

    private void setOther(YxcUserVO target) {
    }

    @Override
    public YxcUserVO getById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        YxcUserVO result = null;
        YxcUser record = super.getById(id);
        if (record != null) {
            result = new YxcUserVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(YxcUserDTO dto) {
        valParams(dto);
        YxcUser record = new YxcUser();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(YxcUserDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        YxcUser record = new YxcUser();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(YxcUserDTO dto) {
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        String username = dto.getUsername();
        if (StrUtil.isEmpty(username)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        String uid = dto.getUid();
        if (StrUtil.isEmpty(uid)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        YxcUserVO byId = this.getById(id);
        if (byId != null) {
            Integer auth = byId.getAuth();
            if (!AuthEnum.delete(auth)) {
                throw new BizException("The current user is not allowed to delete","当前用户不允许删除");
            }
            userTokenStateService.remove(Wrappers.lambdaQuery(UserTokenState.class).eq(UserTokenState::getUserId,id));
            TokenHelper.removeToken(byId.getId());
        } else {
            return true;
        }
        return super.removeById(id);
    }


    @Override
    public YxcUserVO getUserByUserName(String username,String uid) {
        if (StrUtil.isEmpty(username) || StrUtil.isEmpty(uid)) {
            return null;
        }
        YxcUserVO resultUserVO = new YxcUserVO();
        LambdaQueryWrapper<YxcUser> lqw = new LambdaQueryWrapper<>();
        lqw.eq(YxcUser::getUsername,username);
        lqw.eq(YxcUser::getUid,uid);
        YxcUser one = this.getOne(lqw,false);
        if (one != null) {
            BeanUtil.copyProperties(one,resultUserVO);
            return resultUserVO;
        }
        return null;
    }

    @Override
    public String generateEncryptPassword(String password,String salt) {
        if (StrUtil.isEmpty(password) || StrUtil.isEmpty(salt)) {
            log.warn("password or salt is empty");
            return null;
        }
        String combined = password + salt;
        return DigestUtils.md5DigestAsHex(combined.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public YxcUserVO getYxcUser() {
        GlobalRequestDTO requestData = AuthorizationDataUtil.getRequestData();
        Long userId = requestData.getUserId();
        YxcUserVO byId = this.getById(userId);
        if (byId != null) {
            byId.setPassword(null);
            byId.setSalt(null);
        }
        return byId;
    }

    @Override
    public Long addUser(YxcUserAddDTO dto) {
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        String password = dto.getPassword();
        if (StrUtil.isEmpty(password)) {
            throw new BizException(ResultCode.PASSWORD_NULL);
        }
        String username = dto.getUsername();
        if (StrUtil.isBlank(username)) {
            throw new BizException(ResultCode.USERNAME_NULL);
        }
        if (StrUtil.isBlank(dto.getUid())) {
            dto.setUid(AuthorizationDataUtil.getRequestData().getUid());
        }
        YxcUserQuery yxcUserQuery = new YxcUserQuery();
        yxcUserQuery.setUid(dto.getUid());
        yxcUserQuery.setUsername(username);

        List<YxcUserVO> yxcUserVOS = this.queryList(yxcUserQuery);
        if (CollUtil.isNotEmpty(yxcUserVOS)) {
            throw new BizException(ResultCode.USER_ALREADY_EXIST);
        }
        //todo 关联普通角色
        String salt = RandomUtil.randomChar(5);
        YxcUserDTO yxcUserDTO = BeanUtil.copyBeanProp(dto,YxcUserDTO.class);
        yxcUserDTO.setSalt(salt);
        yxcUserDTO.setPassword(generateEncryptPassword(password,salt));
        yxcUserDTO.setAuth(SystemConstants.AUTH_CODE_DELETE_EDIT);
        yxcUserDTO.setUpdateTime(System.currentTimeMillis());
        yxcUserDTO.setState(EnableEnum.ENABLE.getValue());
        yxcUserDTO.setId(SnowflakeIdFactory.SNOW.nextId());
        yxcUserDTO.setUpdateTime(System.currentTimeMillis());
        this.add(yxcUserDTO);
        return yxcUserDTO.getId();
    }

    @Override
    public Boolean updateUser(YxcUserUpdateDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        YxcUserVO byId = this.getById(dto.getId());
        if (byId == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        byId.setUpdateTime(System.currentTimeMillis());
        byId.setPhone(dto.getPhone());
        byId.setNickName(dto.getNickName());
        byId.setNote(dto.getNote());
        if (dto.getState() != null) {
            byId.setState(dto.getState());
        }
        byId.setAvatar(dto.getAvatar());

        if (StrUtil.isNotBlank(dto.getUsername())) {
            byId.setUsername(dto.getUsername());
            YxcUserQuery yxcUserQuery = new YxcUserQuery();
            yxcUserQuery.setUid(byId.getUid());
            yxcUserQuery.setUsername(dto.getUsername());
            List<YxcUserVO> yxcUserVOS = this.queryList(yxcUserQuery);
            if (CollUtil.isNotEmpty(yxcUserVOS) && !yxcUserVOS.get(0).getId().equals(dto.getId())) {
                throw new BizException(ResultCode.USER_NAME_ALREADY_EXIST);
            }
        }
        if (StrUtil.isNotBlank(dto.getPassword())) {
            dto.setPassword(generateEncryptPassword(dto.getPassword(),byId.getSalt()));
        }
        byId.setUpdateTime(System.currentTimeMillis());
        UserTokenState one = userTokenStateService.getOne(Wrappers.lambdaQuery(UserTokenState.class).eq(UserTokenState::getUserId,byId.getId()),false);
        if (one != null && byId.getState() != null) {
            one.setEnable(byId.getState());
            userTokenStateService.updateById(one);
            TokenHelper.removeToken(byId.getId());
        }

        return this.updateById(BeanUtil.copyBeanProp(byId,YxcUserDTO.class));
    }

    public static void main(String[] args) {
        YxcUserServiceImpl yxcUserService = new YxcUserServiceImpl();
        String aabb6666 = yxcUserService.generateEncryptPassword("aabb6666","1");
        String aabb66661 = yxcUserService.generateEncryptPassword("aabb6666","1");
        System.out.println(aabb6666);
        System.out.println(aabb66661);

    }

    private LambdaQueryWrapper<YxcUser> getWrapper(YxcUserQuery query) {
        LambdaQueryWrapper<YxcUser> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(YxcUser::getId,query.getId());
            }
            if (StrUtil.isNotEmpty(query.getUsername())) {
                lqw.eq(YxcUser::getUsername,query.getUsername());
            }
            if (StrUtil.isNotEmpty(query.getPassword())) {
                lqw.eq(YxcUser::getPassword,query.getPassword());
            }
            if (StrUtil.isNotEmpty(query.getNote())) {
                lqw.eq(YxcUser::getNote,query.getNote());
            }
            if (query.getCreateTime() != null) {
                lqw.eq(YxcUser::getCreateTime,query.getCreateTime());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(YxcUser::getUpdateTime,query.getUpdateTime());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(YxcUser::getCreateUserId,query.getCreateUserId());
            }
            if (query.getUpdateUserId() != null) {
                lqw.eq(YxcUser::getUpdateUserId,query.getUpdateUserId());
            }
            if (StrUtil.isNotEmpty(query.getPhone())) {
                lqw.eq(YxcUser::getPhone,query.getPhone());
            }
            if (StrUtil.isNotEmpty(query.getUid())) {
                lqw.eq(YxcUser::getUid,query.getUid());
            }
            if (StrUtil.isNotEmpty(query.getSalt())) {
                lqw.eq(YxcUser::getSalt,query.getSalt());
            }
            if (StrUtil.isNotEmpty(query.getNickName())) {
                lqw.eq(YxcUser::getNickName,query.getNickName());
            }
            if (StrUtil.isNotEmpty(query.getAvatar())) {
                lqw.eq(YxcUser::getAvatar,query.getAvatar());
            }
            if (query.getState() != null) {
                lqw.eq(YxcUser::getState,query.getState());
            }
            if (query.getAuth() != null) {
                lqw.eq(YxcUser::getAuth,query.getAuth());
            }
            if (query.getRoleInitUserQuery()) {
                lqw.likeRight(YxcUser::getUsername,SystemConstants.INIT_USERNAME);
            }
        }
        lqw.orderByDesc(YxcUser::getId);
        return lqw;
    }
}
