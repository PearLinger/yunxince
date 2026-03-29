package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.AssessmentReport;
import com.yunxince.intelligentsoul.entity.AssessmentVideo;
import com.yunxince.intelligentsoul.mapper.AssessmentVideoMapper;
import com.yunxince.intelligentsoul.service.AssessmentVideoService;
import com.yunxince.intelligentsoul.dto.AssessmentVideoDTO;
import com.yunxince.intelligentsoul.vo.AssessmentVideoVO;
import com.yunxince.intelligentsoul.query.AssessmentVideoQuery;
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
 * @since 2025-01-26
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentVideoServiceImpl extends ServiceImpl<AssessmentVideoMapper, AssessmentVideo> implements AssessmentVideoService {

	@Override
    public PageDTO<AssessmentVideoVO> queryPage(PageDTO<AssessmentVideoQuery> pageDTO) {
        Page<AssessmentVideo> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<AssessmentVideo> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, AssessmentVideoVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<AssessmentVideoVO> queryList(AssessmentVideoQuery query) {
        LambdaQueryWrapper<AssessmentVideo> lqw = getWrapper(query);
        List<AssessmentVideo> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,AssessmentVideoVO.class,(source, target) -> setOther(target));
    }

    private void setOther(AssessmentVideoVO target) {
    }

    @Override
    public AssessmentVideoVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentVideoVO result = null;
        AssessmentVideo record = super.getById(id);
        if(record != null){
            result = new AssessmentVideoVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(AssessmentVideoDTO dto){
        valParams(dto);
        AssessmentVideo record = new AssessmentVideo();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(AssessmentVideoDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        AssessmentVideo record = new AssessmentVideo();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(AssessmentVideoDTO dto){
    }

    @Override
    public Boolean removeById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(id);
    }

    @Override
    public Integer countByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        Long aLong = this.getBaseMapper().selectCount(new LambdaQueryWrapper<AssessmentVideo>().eq(AssessmentVideo::getAssessmentUserId,userId));
        if (aLong == null) {
            return 0;
        }
        return aLong.intValue();
    }

    private LambdaQueryWrapper<AssessmentVideo> getWrapper(AssessmentVideoQuery query) {
        LambdaQueryWrapper<AssessmentVideo> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(AssessmentVideo::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getVideo())){
                lqw.eq(AssessmentVideo::getVideo, query.getVideo());
            }
            if(StrUtil.isNotEmpty(query.getNote())){
                lqw.eq(AssessmentVideo::getNote, query.getNote());
            }
            if(query.getAssessmentUserId() != null){
                lqw.eq(AssessmentVideo::getAssessmentUserId, query.getAssessmentUserId());
            }
            if(StrUtil.isNotEmpty(query.getName())){
                lqw.eq(AssessmentVideo::getName, query.getName());
            }
            if(query.getCreateTime() != null){
                lqw.eq(AssessmentVideo::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(AssessmentVideo::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(AssessmentVideo::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(AssessmentVideo::getUpdateUserId, query.getUpdateUserId());
            }
            if(query.getSize() != null){
                lqw.eq(AssessmentVideo::getSize, query.getSize());
            }
        }
        lqw.orderByDesc(AssessmentVideo::getId);
        return lqw;
    }
}
