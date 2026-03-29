package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.dto.GraphRecordSimpleDTO;
import com.yunxince.intelligentsoul.dto.StartQuestionDTO;
import com.yunxince.intelligentsoul.entity.dto.AssessmentQuestionRecordDTO;
import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import com.yunxince.intelligentsoul.entity.po.AssessmentActionPO;
import com.yunxince.intelligentsoul.entity.po.AssessmentGraphDataPO;
import com.yunxince.intelligentsoul.entity.po.AssessmentGraphRecordPO;
import com.yunxince.intelligentsoul.entity.po.PeakValleyPO;

import java.util.List;

/**
 * <p>
 * 测评图谱表 服务类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
public interface IAssessmentGraphRecordService {

    List<AssessmentGraphRecordPO> listAssessmentGraphRecord(Long assessmentUserId);

    StartQuestionDTO startQuestion(Long questionArrangeId, String questionCode);

    Long endQuestion(Long questionAnswerRecordId);

    Long answerQuestion(Long questionAnswerRecordId, String answer);

    Integer countByUserId(Long userId);

    GraphRecordSimpleDTO startRecord(Long assessmentQuestionId, Integer type);

    Long endRecord(Long assessmentGraphRecordId);

    AssessmentGraphDataPO getAssessmentGraphData(Long assessmentGraphRecordId);

    List<AssessmentQuestionRecordDTO> listQuestionRecord(Long assessmentGraphRecordId);

    Long deviceDataFileToGraphData(long dataTreeId, long assessmentUserId, long assessmentGraphRecordId, int type);

    void calPeakAndValley(long assessmentGraphDataId, List<DeviceDataDTO> deviceDataList);

    PeakValleyPO getAssessmentGraphDataPeakValley(Long assessmentGraphDataId);

    DeviceStateEnum getDeviceState(Long assessmentGraphRecordId);

    Integer updateAssessmentRecordNote(Long id, String note);

    /**
     * 设置滤波参数
     * @param filteringParam
     * @return
     */
    Integer setFilterCutOff(Double filteringParam);

    Long doAction(Long assessmentGraphRecordId, Integer actionType);

    List<AssessmentActionPO> listAction(Long assessmentGraphRecordId);
}
