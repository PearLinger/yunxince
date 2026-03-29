package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import com.yunxince.intelligentsoul.entity.po.QuestionArrangePO;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 测评问题表 服务类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
public interface IAssessmentQuestionService extends IService<AssessmentQuestionPO>{

    /**
     * 新建测评问题
     *
     * @param assessmentUserId   测评用户id
     * @param questionTemplateId 问题模板id
     * @return {@link Integer }
     */
    Integer add(Long assessmentUserId, Long questionTemplateId);

    /**
     * 测评问题列表
     *
     * @param assessmentUserId 测评用户id
     * @return {@link List }<{@link AssessmentQuestionPO }>
     */
    List<AssessmentQuestionPO> listAssessmentQuestion(Long assessmentUserId);

    Integer countByUserId(Long userId);

    Integer copy(Long assessmentQuestionId);

    Integer saveToTemplate(Long assessmentQuestionId);

    Integer delete(Long id);

    void copyAssessmentQuestion(Long templateAssessmentUserId, Long assessmentQuestionId, List<Long> assessmentUserIds);

    Integer updateAssessmentQuestionNote(Long id, String note);
}
