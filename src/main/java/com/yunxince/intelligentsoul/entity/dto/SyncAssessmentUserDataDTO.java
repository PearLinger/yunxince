package com.yunxince.intelligentsoul.entity.dto;

import com.yunxince.intelligentsoul.entity.AssessmentFile;
import com.yunxince.intelligentsoul.entity.AssessmentReport;
import com.yunxince.intelligentsoul.entity.AssessmentVideo;
import com.yunxince.intelligentsoul.entity.po.*;
import lombok.Data;

import java.util.List;


@Data
public class SyncAssessmentUserDataDTO {


    private Long dataTreeId;

    /**
     * 项目下评测用户信息
     */
    private AssessmentUserPO assessmentUserPO;


    /**
     * 评测问题
     */
    private List<AssessmentQuestionPO> assessmentQuestionPOList;

    /**
     * 问题关联模板
     */
    private List<QuestionTemplatePO> questionTemplatePOList;

    /**
     * 模板下问题
     */
    private List<QuestionPO> questionPOList;

    /**
     * 模板下问题编排记录
     */
    private List<QuestionArrangePO> questionArrangePOList;



    /**
     * 经过评测的模板
     */
    private List<QuestionTemplatePO> doAssessmentQuestionTemplatePOList;

    /**
     * 模板下问题
     */
    private List<QuestionPO> doAssessmentQuestionPOList;

    /**
     * 模板下问题编排记录
     */
    private List<QuestionArrangePO> doAssessmentQuestionArrangePOList;




    /**
     * 评测图谱记录
     */
    private List<AssessmentGraphRecordPO> assessmentGraphRecordPOList;


    /**
     * 数据记录表
     */
    private List<AssessmentGraphDataPO> assessmentGraphDataPOList;

    /**
     * 问题回答记录
     */
    private List<AssessmentQuestionRecordPO> assessmentQuestionRecordPOList;


    /**
     * 波峰波谷记录数据
     */
    private List<PeakValleyPO> peakValleyPOList;



    /**
     * 评测文件
     */
    private List<AssessmentFile> assessmentFileList;

    /**
     * 评测视频
     */
    private List<AssessmentVideo> assessmentVideoList;

    /**
     * 评测报告
     */
    private List<AssessmentReport> assessmentReportList;
}
