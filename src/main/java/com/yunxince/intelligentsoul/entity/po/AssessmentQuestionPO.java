package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * <p>
 * 测评问题表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("assessment_question")
public class AssessmentQuestionPO extends BaseModel<AssessmentQuestionPO> {

    private static final long serialVersionUID = 1L;

    /**
     * 所属评测用户id
     */
    private Long assessmentUserId;

    /**
     * 来源模板名称
     */
    private String questionTemplateName;

    /**
     * 备注
     */
    private String note;

    /**
     * 图谱数量
     */
    private Integer graphNum;

    /**
     * 模板快照
     */
    private Long questionTemplateId;


    /**
     * 问题模板名称
     */
    private String name;

    /**
     * 模板编码
     */
    private String questionTemplateCode;

}
