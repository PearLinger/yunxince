package com.yunxince.intelligentsoul.entity.dto;


import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionRecordPO;
import lombok.Data;

@Data
public class AssessmentQuestionRecordDTO {

    private Long id;

    private Long startTime;

    private Long endTime;

    private Long askTime;

    /**
     * 答案
     */
    private String answer;

    /**
     * 问题在模板中编码
     */
    private String questionCode;


    private Long questionId;


    private Long questionArrangeId;


    /**
     * 问题
     */
    private String question;

    /**
     * 是否选中
     */
    private Integer selected;

    public static AssessmentQuestionRecordPO getStartQuestionAnswerRecordPO(Long time, Long questionArrangeId,String questionCode) {
        AssessmentQuestionRecordPO assessmentQuestionRecordPO = new AssessmentQuestionRecordPO();
        assessmentQuestionRecordPO.setId(SnowflakeIdFactory.SNOW.nextId());
        assessmentQuestionRecordPO.setQuestionCode(questionCode);
        assessmentQuestionRecordPO.setQuestionArrangeId(questionArrangeId);

        assessmentQuestionRecordPO.setStartTime(time);
        assessmentQuestionRecordPO.setEndTime(0L);
        assessmentQuestionRecordPO.setAskTime(0L);
        assessmentQuestionRecordPO.setAnswer("");

        assessmentQuestionRecordPO.setCreateTime(time);
        assessmentQuestionRecordPO.setUpdateTime(time);
        //todo userId
        assessmentQuestionRecordPO.setCreateUserId(0L);
        return assessmentQuestionRecordPO;
    }
}
