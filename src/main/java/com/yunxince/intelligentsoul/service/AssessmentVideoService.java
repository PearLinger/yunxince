package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.entity.AssessmentVideo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.dto.AssessmentVideoDTO;
import com.yunxince.intelligentsoul.vo.AssessmentVideoVO;
import com.yunxince.intelligentsoul.query.AssessmentVideoQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
public interface AssessmentVideoService extends IService<AssessmentVideo> {

    PageDTO<AssessmentVideoVO> queryPage(PageDTO<AssessmentVideoQuery> pageDTO);

    List<AssessmentVideoVO> queryList(AssessmentVideoQuery query);

    AssessmentVideoVO getById(Long id);

    Boolean add(AssessmentVideoDTO dto);

    Boolean updateById(AssessmentVideoDTO dto);

    Boolean removeById(Long id);

    Integer countByUserId(Long userId);
}
