package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.UserRole;
import com.yunxince.intelligentsoul.mapper.UserRoleMapper;
import com.yunxince.intelligentsoul.service.UserRoleService;
import com.yunxince.intelligentsoul.dto.UserRoleDTO;
import com.yunxince.intelligentsoul.vo.UserRoleVO;
import com.yunxince.intelligentsoul.query.UserRoleQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.PageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;
import java.util.List;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

	@Override
    public PageDTO<UserRoleVO> queryPage(PageDTO<UserRoleQuery> pageDTO) {
        Page<UserRole> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<UserRole> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, UserRoleVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<UserRoleVO> queryList(UserRoleQuery query) {
        LambdaQueryWrapper<UserRole> lqw = getWrapper(query);
        List<UserRole> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,UserRoleVO.class,(source, target) -> setOther(target));
    }

    @Override
    public List<UserRole> getUserRoleVOByUserId(Long userId) {
        if(userId==null) return null;
        LambdaQueryWrapper<UserRole> lqw = new LambdaQueryWrapper<>();
        lqw.eq(UserRole::getUserId,userId);
        List<UserRole> list = this.list(lqw);
        return list;
    }

    private void setOther(UserRoleVO target) {
    }

    @Override
    public UserRoleVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        UserRoleVO result = null;
        UserRole record = super.getById(id);
        if(record != null){
            result = new UserRoleVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(UserRoleDTO dto){
        valParams(dto);
        UserRole record = new UserRole();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(UserRoleDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        UserRole record = new UserRole();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(UserRoleDTO dto){
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    private LambdaQueryWrapper<UserRole> getWrapper(UserRoleQuery query) {
        LambdaQueryWrapper<UserRole> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(UserRole::getId, query.getId());
            }
            if(query.getUserId() != null){
                lqw.eq(UserRole::getUserId, query.getUserId());
            }
            if(query.getRoleId() != null){
                lqw.eq(UserRole::getRoleId, query.getRoleId());
            }
            if(query.getCreateTime() != null){
                lqw.eq(UserRole::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(UserRole::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(UserRole::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(UserRole::getUpdateUserId, query.getUpdateUserId());
            }
        }
        lqw.orderByDesc(UserRole::getId);
        return lqw;
    }
}
