package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.entity.AssessmentReport;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import com.yunxince.intelligentsoul.mapper.AssessmentReportMapper;
import com.yunxince.intelligentsoul.service.AssessmentReportService;
import com.yunxince.intelligentsoul.dto.AssessmentReportDTO;
import com.yunxince.intelligentsoul.vo.AssessmentReportVO;
import com.yunxince.intelligentsoul.query.AssessmentReportQuery;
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
 * 报告 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentReportServiceImpl extends ServiceImpl<AssessmentReportMapper, AssessmentReport> implements AssessmentReportService {

	@Override
    public PageDTO<AssessmentReportVO> queryPage(PageDTO<AssessmentReportQuery> pageDTO) {
        Page<AssessmentReport> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<AssessmentReport> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, AssessmentReportVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<AssessmentReportVO> queryList(AssessmentReportQuery query) {
        LambdaQueryWrapper<AssessmentReport> lqw = getWrapper(query);
        List<AssessmentReport> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,AssessmentReportVO.class,(source, target) -> setOther(target));
    }

    private void setOther(AssessmentReportVO target) {
    }

    @Override
    public AssessmentReportVO getById(Long id){
        if (ObjectUtil.isNull(id)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentReportVO result = null;
        AssessmentReport record = super.getById(id);
        if(record != null){
            result = new AssessmentReportVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(AssessmentReportDTO dto){
        valParams(dto);
        AssessmentReport record = new AssessmentReport();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateById(AssessmentReportDTO dto){
        if(ObjectUtil.isNull(dto.getId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        AssessmentReport record = new AssessmentReport();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(AssessmentReportDTO dto){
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
        Long aLong = this.getBaseMapper().selectCount(new LambdaQueryWrapper<AssessmentReport>().eq(AssessmentReport::getAssessmentUserId,userId));
        if (aLong == null) {
            return 0;
        }
        return aLong.intValue();
    }

    private LambdaQueryWrapper<AssessmentReport> getWrapper(AssessmentReportQuery query) {
        LambdaQueryWrapper<AssessmentReport> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(AssessmentReport::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getNote())){
                lqw.eq(AssessmentReport::getNote, query.getNote());
            }
            if(StrUtil.isNotEmpty(query.getReport())){
                lqw.eq(AssessmentReport::getReport, query.getReport());
            }
            if(query.getAssessmentUserId() != null){
                lqw.eq(AssessmentReport::getAssessmentUserId, query.getAssessmentUserId());
            }
            if(StrUtil.isNotEmpty(query.getName())){
                lqw.eq(AssessmentReport::getName, query.getName());
            }
            if(query.getCreateTime() != null){
                lqw.eq(AssessmentReport::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(AssessmentReport::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(AssessmentReport::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(AssessmentReport::getUpdateUserId, query.getUpdateUserId());
            }
            if(StrUtil.isNotEmpty(query.getReportContentConfig())){
                lqw.eq(AssessmentReport::getReportContentConfig, query.getReportContentConfig());
            }
        }
        lqw.orderByDesc(AssessmentReport::getId);
        return lqw;
    }
}
