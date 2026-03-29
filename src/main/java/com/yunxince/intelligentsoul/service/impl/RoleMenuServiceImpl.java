package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.RoleMenu;
import com.yunxince.intelligentsoul.mapper.RoleMenuMapper;
import com.yunxince.intelligentsoul.service.RoleMenuService;
import com.yunxince.intelligentsoul.dto.RoleMenuDTO;
import com.yunxince.intelligentsoul.vo.RoleMenuVO;
import com.yunxince.intelligentsoul.query.RoleMenuQuery;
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
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {

	@Override
    public PageDTO<RoleMenuVO> queryPage(PageDTO<RoleMenuQuery> pageDTO) {
        Page<RoleMenu> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<RoleMenu> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, RoleMenuVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<RoleMenuVO> queryList(RoleMenuQuery query) {
        LambdaQueryWrapper<RoleMenu> lqw = getWrapper(query);
        List<RoleMenu> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,RoleMenuVO.class,(source, target) -> setOther(target));
    }

    private void setOther(RoleMenuVO target) {
    }

    @Override
    public RoleMenuVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        RoleMenuVO result = null;
        RoleMenu record = super.getById(id);
        if(record != null){
            result = new RoleMenuVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(RoleMenuDTO dto){
        valParams(dto);
        RoleMenu record = new RoleMenu();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(RoleMenuDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        RoleMenu record = new RoleMenu();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(RoleMenuDTO dto){
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    private LambdaQueryWrapper<RoleMenu> getWrapper(RoleMenuQuery query) {
        LambdaQueryWrapper<RoleMenu> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(RoleMenu::getId, query.getId());
            }
            if(query.getRoleId() != null){
                lqw.eq(RoleMenu::getRoleId, query.getRoleId());
            }
            if(query.getMenuId() != null){
                lqw.eq(RoleMenu::getMenuId, query.getMenuId());
            }
            if(query.getCreateTime() != null){
                lqw.eq(RoleMenu::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(RoleMenu::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(RoleMenu::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(RoleMenu::getUpdateUserId, query.getUpdateUserId());
            }
        }
        lqw.orderByDesc(RoleMenu::getId);
        return lqw;
    }
}
