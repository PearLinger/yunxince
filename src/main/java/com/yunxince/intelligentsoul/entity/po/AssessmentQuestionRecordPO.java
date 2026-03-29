package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
@TableName("assessment_question_record")
public class AssessmentQuestionRecordPO extends BaseModel<AssessmentQuestionRecordPO> {

    private Long id;

    private Long startTime;

    private Long endTime;

    private Long askTime;

    private String answer;

    /**
     * 问题编码
     */
    private String questionCode;

    private Long questionArrangeId;
}
