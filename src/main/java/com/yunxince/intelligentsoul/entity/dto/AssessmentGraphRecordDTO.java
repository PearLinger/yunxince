package com.yunxince.intelligentsoul.entity.dto;


import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.AssessmentGraphRecordPO;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import lombok.Data;

@Data
public class AssessmentGraphRecordDTO {


    public static AssessmentGraphRecordPO initAssessmentGraphRecord(AssessmentQuestionPO assessmentQuestion, Long newQuestionTemplateId, long graphCount, Integer type) {
        AssessmentGraphRecordPO assessmentGraphRecordPO = new AssessmentGraphRecordPO();
        assessmentGraphRecordPO.setId(SnowflakeIdFactory.SNOW.nextId());
        assessmentGraphRecordPO.setAssessmentQuestionId(assessmentQuestion.getId());
        assessmentGraphRecordPO.setAssessmentUserId(assessmentQuestion.getAssessmentUserId());
        assessmentGraphRecordPO.setName(assessmentQuestion.getName() + "第" + (graphCount + 1) + "图谱");
        assessmentGraphRecordPO.setTime(0);
        assessmentGraphRecordPO.setAssessmentStartTime(System.currentTimeMillis());
        assessmentGraphRecordPO.setAssessmentEndTime(0L);
        assessmentGraphRecordPO.setVideo("");
        assessmentGraphRecordPO.setResult("无");
        assessmentGraphRecordPO.setNote("");
        assessmentGraphRecordPO.setQuestionTemplateId(newQuestionTemplateId);
        long createTime = System.currentTimeMillis();
        assessmentGraphRecordPO.setCreateTime(createTime);
        assessmentGraphRecordPO.setUpdateTime(createTime);
        assessmentGraphRecordPO.setType(type);
        return assessmentGraphRecordPO;
    }

}
