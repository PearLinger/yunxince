package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.Menu;
import com.yunxince.intelligentsoul.mapper.MenuMapper;
import com.yunxince.intelligentsoul.service.MenuService;
import com.yunxince.intelligentsoul.dto.MenuDTO;
import com.yunxince.intelligentsoul.vo.MenuVO;
import com.yunxince.intelligentsoul.query.MenuQuery;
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
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

	@Override
    public PageDTO<MenuVO> queryPage(PageDTO<MenuQuery> pageDTO) {
        Page<Menu> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<Menu> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, MenuVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<MenuVO> queryList(MenuQuery query) {
        LambdaQueryWrapper<Menu> lqw = getWrapper(query);
        List<Menu> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,MenuVO.class,(source, target) -> setOther(target));
    }

    private void setOther(MenuVO target) {
    }

    @Override
    public MenuVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        MenuVO result = null;
        Menu record = super.getById(id);
        if(record != null){
            result = new MenuVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(MenuDTO dto){
        valParams(dto);
        Menu record = new Menu();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(MenuDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        Menu record = new Menu();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(MenuDTO dto){
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    private LambdaQueryWrapper<Menu> getWrapper(MenuQuery query) {
        LambdaQueryWrapper<Menu> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(Menu::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getName())){
                lqw.eq(Menu::getName, query.getName());
            }
            if(StrUtil.isNotEmpty(query.getCode())){
                lqw.eq(Menu::getCode, query.getCode());
            }
            if(query.getParentId() != null){
                lqw.eq(Menu::getParentId, query.getParentId());
            }
            if(StrUtil.isNotEmpty(query.getPath())){
                lqw.eq(Menu::getPath, query.getPath());
            }
            if(StrUtil.isNotEmpty(query.getIcon())){
                lqw.eq(Menu::getIcon, query.getIcon());
            }
            if(StrUtil.isNotEmpty(query.getType())){
                lqw.eq(Menu::getType, query.getType());
            }
            if(query.getSortOrder() != null){
                lqw.eq(Menu::getSortOrder, query.getSortOrder());
            }
            if(query.getCreateTime() != null){
                lqw.eq(Menu::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(Menu::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(Menu::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(Menu::getUpdateUserId, query.getUpdateUserId());
            }
        }
        lqw.orderByDesc(Menu::getId);
        return lqw;
    }
}
