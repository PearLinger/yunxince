package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("assessment_action")
public class AssessmentActionPO extends BaseModel<AssessmentActionPO> {


    private Integer actionType;

    private Long assessmentGraphRecordId;

}
