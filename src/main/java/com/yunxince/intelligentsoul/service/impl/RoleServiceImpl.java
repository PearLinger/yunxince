package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.dto.RoleAddDTO;
import com.yunxince.intelligentsoul.entity.Role;
import com.yunxince.intelligentsoul.enums.AuthEnum;
import com.yunxince.intelligentsoul.mapper.RoleMapper;
import com.yunxince.intelligentsoul.service.RoleService;
import com.yunxince.intelligentsoul.dto.RoleDTO;
import com.yunxince.intelligentsoul.vo.RoleVO;
import com.yunxince.intelligentsoul.query.RoleQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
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
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

	@Override
    public PageDTO<RoleVO> queryPage(PageDTO<RoleQuery> pageDTO) {
        Page<Role> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<Role> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, RoleVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<RoleVO> queryList(RoleQuery query) {
        LambdaQueryWrapper<Role> lqw = getWrapper(query);
        List<Role> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,RoleVO.class,(source, target) -> setOther(target));
    }

    private void setOther(RoleVO target) {
    }

    @Override
    public RoleVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        RoleVO result = null;
        Role record = super.getById(id);
        if(record != null){
            result = new RoleVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(RoleDTO dto){
        valParams(dto);
        Role record = new Role();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean addRole(RoleAddDTO dto) {
        RoleDTO roleDTO = BeanUtil.copyBeanProp(dto,RoleDTO.class);
        roleDTO.setAuth(AuthEnum.EDIT_DELETE.getValue());
        roleDTO.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        roleDTO.setUpdateTime(System.currentTimeMillis());
        checkRoleName(roleDTO);
        this.add(roleDTO);
        return true;
    }

    private void checkRoleName(RoleDTO roleDTO) {
        String roleName = roleDTO.getRoleName();
        LambdaQueryWrapper<Role> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Role::getRoleName, roleName);
        lqw.eq(Role::getUid, AuthorizationDataUtil.getRequestData().getUid());
        Role role = this.getOne(lqw,false);
        if (role != null && !role.getId().equals(roleDTO.getId())) {
            throw new BizException(ResultCode.ROLE_EXIST);
        }
    }

    @Override
    public Boolean updateById(RoleDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        checkRoleName(dto);
        Role record = new Role();
        BeanUtil.copyProperties(dto,record);
        record.setUpdateTime(System.currentTimeMillis());
        return this.updateById(record);
    }

    private void valParams(RoleDTO dto){
        if (dto == null || StrUtil.isBlank(dto.getRoleName())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    private LambdaQueryWrapper<Role> getWrapper(RoleQuery query) {
        LambdaQueryWrapper<Role> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(Role::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getRoleName())){
                lqw.eq(Role::getRoleName, query.getRoleName());
            }
            if(StrUtil.isNotEmpty(query.getRoleCode())){
                lqw.eq(Role::getRoleCode, query.getRoleCode());
            }
            if(StrUtil.isNotEmpty(query.getNote())){
                lqw.eq(Role::getNote, query.getNote());
            }
            if(query.getCreateTime() != null){
                lqw.eq(Role::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(Role::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(Role::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(Role::getUpdateUserId, query.getUpdateUserId());
            }
            if(StrUtil.isNotEmpty(query.getUid())){
                lqw.eq(Role::getUid, query.getUid());
            }
            if (CollUtil.isNotEmpty(query.getIds())) {
                lqw.in(Role::getId,query.getIds());
            }
        }
        lqw.orderByDesc(Role::getId);
        return lqw;
    }
}
