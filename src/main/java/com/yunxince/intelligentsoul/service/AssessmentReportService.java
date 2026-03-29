package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.AssessmentReport;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.AssessmentReportDTO;
import com.yunxince.intelligentsoul.vo.AssessmentReportVO;
import com.yunxince.intelligentsoul.query.AssessmentReportQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import java.util.List;

/**
 * <p>
 * 报告 服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
public interface AssessmentReportService extends IService<AssessmentReport> {

    PageDTO<AssessmentReportVO> queryPage(PageDTO<AssessmentReportQuery> pageDTO);

    List<AssessmentReportVO> queryList(AssessmentReportQuery query);

    AssessmentReportVO getById(Long id);

    Boolean add(AssessmentReportDTO dto);

    Boolean updateById(AssessmentReportDTO dto);

    Boolean removeById(Long id);

    Integer countByUserId(Long userId);
}
