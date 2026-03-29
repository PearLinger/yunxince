package com.yunxince.intelligentsoul.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yunxince.intelligentsoul.common.BaseModel;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.common.util.*;
import com.yunxince.intelligentsoul.dto.GraphRecordSimpleDTO;
import com.yunxince.intelligentsoul.dto.StartQuestionDTO;
import com.yunxince.intelligentsoul.entity.dto.AssessmentGraphRecordDTO;
import com.yunxince.intelligentsoul.entity.dto.AssessmentQuestionRecordDTO;
import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import com.yunxince.intelligentsoul.entity.dto.PeakValleyDTO;
import com.yunxince.intelligentsoul.entity.po.*;
import com.yunxince.intelligentsoul.mapper.*;
import com.yunxince.intelligentsoul.service.IAssessmentGraphRecordService;
import com.yunxince.intelligentsoul.service.IQuestionTemplateService;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.ws.MyWebSocket;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.common.CommonConstant.OK;
import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.GRAPH_DATA_TYPE;
import static com.yunxince.intelligentsoul.constants.QuestionConstant.COPY_QUESTION_TEMPLATE;

/**
 * <p>
 * 测评图谱表 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Slf4j
@Service
public class AssessmentGraphRecordServiceImpl implements IAssessmentGraphRecordService {


    @Resource
    private DeviceServiceImpl deviceService;

    @Resource
    private AssessmentQuestionMapper assessmentQuestionMapper;

    @Resource
    private AssessmentGraphRecordMapper assessmentGraphRecordMapper;

    @Resource
    private AssessmentQuestionRecordMapper assessmentQuestionRecordMapper;

    @Resource
    private IQuestionTemplateService questionTemplateService;

    @Resource
    private AssessmentGraphDataMapper assessmentGraphDataMapper;

    @Resource
    private QuestionArrangeMapper questionArrangeMapper;

    @Resource
    private QuestionMapper questionMapper;

    @Resource
    private PeakValleyMapper peakValleyMapper;


    @Resource
    private AssessmentUserMapper assessmentUserMapper;

    @Value("${file.path}")
    private String uploadPath;

    @Resource
    private AssessmentActionMapper assessmentActionMapper;

    @Override
    public List<AssessmentGraphRecordPO> listAssessmentGraphRecord(Long assessmentUserId) {
        return assessmentGraphRecordMapper.selectList(new LambdaQueryWrapper<AssessmentGraphRecordPO>()
                .eq(AssessmentGraphRecordPO::getAssessmentUserId, assessmentUserId)
                .gt(AssessmentGraphRecordPO::getAssessmentEndTime, 0L)
                .orderByDesc(AssessmentGraphRecordPO::getId));
    }

    @Override
    public Integer updateAssessmentRecordNote(Long id, String note) {
        return assessmentGraphRecordMapper.update(null, new LambdaUpdateWrapper<AssessmentGraphRecordPO>()
               .eq(AssessmentGraphRecordPO::getId, id)
               .set(AssessmentGraphRecordPO::getNote, note));
    }

    @Override
    public StartQuestionDTO startQuestion(Long questionArrangeId, String questionCode) {
        long time = System.currentTimeMillis();
        SerialCommonUtil.IS_START = true;
        AssessmentQuestionRecordPO assessmentQuestionRecordPO = AssessmentQuestionRecordDTO.getStartQuestionAnswerRecordPO(time, questionArrangeId, questionCode);
        assessmentQuestionRecordMapper.insert(assessmentQuestionRecordPO);
        StartQuestionDTO startQuestionDTO = new StartQuestionDTO();
        startQuestionDTO.setStartTime(time);
        startQuestionDTO.setQuestionAnswerRecordId(assessmentQuestionRecordPO.getId());
        return startQuestionDTO;
    }

    @Override
    public Long endQuestion(Long questionAnswerRecordId) {
        long endTime = System.currentTimeMillis();
        LambdaUpdateWrapper<AssessmentQuestionRecordPO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AssessmentQuestionRecordPO::getId, questionAnswerRecordId);
        updateWrapper.set(AssessmentQuestionRecordPO::getEndTime, endTime);
        assessmentQuestionRecordMapper.update(null, updateWrapper);
        return endTime;
    }

    @Override
    public Long answerQuestion(Long questionAnswerRecordId, String answer) {
        long askTime = System.currentTimeMillis();
        LambdaUpdateWrapper<AssessmentQuestionRecordPO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AssessmentQuestionRecordPO::getId, questionAnswerRecordId);
        updateWrapper.set(AssessmentQuestionRecordPO::getAnswer, answer);
        updateWrapper.set(AssessmentQuestionRecordPO::getAskTime, askTime);
        assessmentQuestionRecordMapper.update(null, updateWrapper);
        return askTime;
    }

    @Override
    public Integer countByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        Long aLong = assessmentGraphRecordMapper.selectCount(new LambdaQueryWrapper<AssessmentGraphRecordPO>().eq(AssessmentGraphRecordPO::getAssessmentUserId, userId));
        if (aLong == null) {
            return 0;
        }
        return aLong.intValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GraphRecordSimpleDTO startRecord(Long assessmentQuestionId, Integer type) {
        //新增测评记录
        SerialCommonUtil.IS_START = false;
        AssessmentQuestionPO assessmentQuestion = assessmentQuestionMapper.selectById(assessmentQuestionId);
        if (assessmentQuestion == null) {
            throw new BizException("ASSESSMENT_QUESTION_NOT_EXIST", "测评问题不存在");
        }

        // 拷贝评测问题
        Long newQuestionTemplateId = questionTemplateService.copyTemplate(assessmentQuestion.getQuestionTemplateId(), COPY_QUESTION_TEMPLATE);

        long graphCount = assessmentGraphRecordMapper.selectCount(new LambdaQueryWrapper<AssessmentGraphRecordPO>()
                .eq(AssessmentGraphRecordPO::getAssessmentQuestionId, assessmentQuestionId)
                .gt(AssessmentGraphRecordPO::getAssessmentEndTime, 0L));
        AssessmentGraphRecordPO assessmentGraphRecordPO = AssessmentGraphRecordDTO.initAssessmentGraphRecord(assessmentQuestion, newQuestionTemplateId, graphCount, type);
        assessmentGraphRecordMapper.insert(assessmentGraphRecordPO);
        deviceService.openDevice(assessmentGraphRecordPO.getId());

        GraphRecordSimpleDTO graphRecordSimpleDTO = new GraphRecordSimpleDTO();
        graphRecordSimpleDTO.setAssessmentGraphRecordId(assessmentGraphRecordPO.getId());
        graphRecordSimpleDTO.setQuestionTemplateId(newQuestionTemplateId);
        MyWebSocket.initAssessmentGraphAndTime(MutablePair.of(assessmentGraphRecordPO.getId(), System.currentTimeMillis()));
        return graphRecordSimpleDTO;
    }


    @Override
    @Transactional
    public Long endRecord(Long assessmentGraphRecordId) {
        SerialCommonUtil.IS_START = false;
        deviceService.closeDevice(assessmentGraphRecordId);
        AssessmentGraphRecordPO assessmentGraphRecordPO = assessmentGraphRecordMapper.selectById(assessmentGraphRecordId);
        if (assessmentGraphRecordPO == null) {
            throw new BizException("ASSESSMENT_GRAPH_RECORD_NOT_EXIST", "图谱记录不存在");
        }
        AssessmentUserPO assessmentUserPO = assessmentUserMapper.selectById(assessmentGraphRecordPO.getAssessmentUserId());
        if (assessmentUserPO == null) {
            throw new BizException("ASSESSMENT_USER_NOT_EXIST", "测评用户不存在");
        }
        assessmentGraphRecordPO.setAssessmentEndTime(System.currentTimeMillis());
        assessmentGraphRecordPO.setTime((int) ((assessmentGraphRecordPO.getAssessmentEndTime() - assessmentGraphRecordPO.getAssessmentStartTime()) / 1000L));
        assessmentGraphRecordPO.setUpdateTime(System.currentTimeMillis());
        assessmentGraphRecordMapper.updateById(assessmentGraphRecordPO);
        return deviceDataFileToGraphData(assessmentUserPO.getDataTreeId(), assessmentUserPO.getId(), assessmentGraphRecordId, GRAPH_DATA_TYPE);
    }


    @Override
    public Long deviceDataFileToGraphData(long dataTreeId, long assessmentUserId, long assessmentGraphRecordId, int type) {
        String dataFileName = FileUtil.getFileName(uploadPath, assessmentGraphRecordId, type);
        List<DeviceDataDTO> deviceDataList = FileUtil.readDataFromFile(dataFileName);
        //存文件
        long dataId = SnowflakeIdFactory.SNOW.nextId();
        String dataPath;
        try {
            dataPath = AvroSerializerUtil.serialize(uploadPath, deviceDataList, dataTreeId, assessmentUserId, dataId);
            log.error("[转储完成]assessmentUserId:{},assessmentGraphRecordId:{},file:{}", assessmentUserId, assessmentGraphRecordId, dataPath);
        } catch (Exception e) {
            log.error("文件存储失败", e);
            throw new BizException("ERROR", "文件存储失败");
        }
        AssessmentGraphDataPO assessmentGraphDataPO = new AssessmentGraphDataPO();
        assessmentGraphDataPO.setId(dataId);
        assessmentGraphDataPO.setAssessmentGraphRecordId(assessmentGraphRecordId);
        assessmentGraphDataPO.setData(dataPath);
        assessmentGraphDataPO.setType(type);
        assessmentGraphDataPO.setUpdateTime(System.currentTimeMillis());
        assessmentGraphDataMapper.insert(assessmentGraphDataPO);
        calPeakAndValley(dataId, deviceDataList);
        return assessmentGraphDataPO.getId();
    }


    @Override
    public void calPeakAndValley(long assessmentGraphDataId, List<DeviceDataDTO> deviceDataList) {
        //找波峰波谷
        List<Double> data = deviceDataList.stream().map(DeviceDataDTO::getSkinCond).map(Double::valueOf).collect(Collectors.toList());
        double[] dataList = new double[data.size()];
        for (int i = 0; i < data.size(); i++) {
            dataList[i] = data.get(i);
        }

        List<Integer> skinCondValleys = PeakDetector.detectPeaks(dataList, 100, 20);
        List<Integer> skinCondPeaks = ValleyDetector.detectValleys(dataList, 100, 20);

        PeakValleyDTO peakValleyDTO = new PeakValleyDTO();
        peakValleyDTO.setSkinCondValleys(skinCondValleys);
        peakValleyDTO.setSkinCondPeaks(skinCondPeaks);

        PeakValleyPO peakValleyPO = new PeakValleyPO();
        peakValleyPO.setId(SnowflakeIdFactory.SNOW.nextId());
        peakValleyPO.setAssessmentGraphDataId(assessmentGraphDataId);
        peakValleyPO.setPeakValley(JsonUtils.toJson(peakValleyDTO));
        peakValleyPO.setUpdateTime(System.currentTimeMillis());
        peakValleyMapper.insert(peakValleyPO);
    }


    @Override
    public PeakValleyPO getAssessmentGraphDataPeakValley(Long assessmentGraphDataId) {
        return peakValleyMapper.selectOne(new LambdaQueryWrapper<PeakValleyPO>().eq(PeakValleyPO::getAssessmentGraphDataId, assessmentGraphDataId).last("LIMIT 1"));
    }


    @Override
    public AssessmentGraphDataPO getAssessmentGraphData(Long assessmentGraphRecordId) {
        AssessmentGraphDataPO assessmentGraphData = assessmentGraphDataMapper.selectOne(new LambdaQueryWrapper<AssessmentGraphDataPO>()
                .eq(AssessmentGraphDataPO::getAssessmentGraphRecordId, assessmentGraphRecordId)
                .eq(AssessmentGraphDataPO::getType, GRAPH_DATA_TYPE).last("LIMIT 1"));
        if (assessmentGraphData == null) {
            return null;
        }
        try {
            List<DeviceDataDTO> dataDTOList = AvroSerializerUtil.deserialize(uploadPath, assessmentGraphData.getData());
            assessmentGraphData.setData(JsonUtils.toJson(dataDTOList));
            return assessmentGraphData;
        } catch (Exception e) {
            log.error("文件读取失败", e);
            throw new BizException("ERROR", "文件读取失败");
        }
    }

    @Override
    public List<AssessmentQuestionRecordDTO> listQuestionRecord(Long assessmentGraphRecordId) {
        List<AssessmentQuestionRecordDTO> questionRecordDTOList = new ArrayList<>();
        AssessmentGraphRecordPO assessmentGraphRecordPO = assessmentGraphRecordMapper.selectById(assessmentGraphRecordId);
        if (assessmentGraphRecordPO == null) {
            throw new BizException("NOT_EXIST", "不存在");
        }
        long questionTemplateId = assessmentGraphRecordPO.getQuestionTemplateId();
        List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaQueryWrapper<QuestionArrangePO>().eq(QuestionArrangePO::getQuestionTemplateId, questionTemplateId));
        if (CollectionUtils.isEmpty(questionArrangePOList)) {
            return Collections.emptyList();
        }
        Map<Long, QuestionArrangePO> questionArrangePOMap = questionArrangePOList.stream().collect(Collectors.toMap(BaseModel::getId, e->e, (e1, e2)->e1));
        List<Long> arrangeIdList = questionArrangePOList.stream().map(BaseModel::getId).collect(Collectors.toList());
        List<AssessmentQuestionRecordPO> assessmentQuestionRecordList = assessmentQuestionRecordMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionRecordPO>()
                .in(AssessmentQuestionRecordPO::getQuestionArrangeId, arrangeIdList)
                .orderByAsc(AssessmentQuestionRecordPO::getCreateTime));

        if (CollectionUtils.isEmpty(assessmentQuestionRecordList)) {
            return questionRecordDTOList;
        }

        Set<String> questionIdSet = assessmentQuestionRecordList.stream().map(AssessmentQuestionRecordPO::getQuestionCode).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(questionIdSet)) {
            return questionRecordDTOList;
        }

        List<QuestionPO> questionPOList = questionMapper.selectList(new LambdaQueryWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateId).in(QuestionPO::getCode, questionIdSet));
        Map<String, QuestionPO> questionPOMap = questionPOList.stream().collect(Collectors.toMap(QuestionPO::getCode, Function.identity()));
        for (AssessmentQuestionRecordPO assessmentQuestionRecordPO : assessmentQuestionRecordList) {
            QuestionPO questionPO = questionPOMap.get(assessmentQuestionRecordPO.getQuestionCode());
            if (questionPO == null) {
                continue;
            }
            AssessmentQuestionRecordDTO assessmentQuestionRecordDTO = new AssessmentQuestionRecordDTO();
            assessmentQuestionRecordDTO.setId(assessmentQuestionRecordPO.getId());
            assessmentQuestionRecordDTO.setStartTime(assessmentQuestionRecordPO.getStartTime());
            assessmentQuestionRecordDTO.setEndTime(assessmentQuestionRecordPO.getEndTime());
            assessmentQuestionRecordDTO.setAskTime(assessmentQuestionRecordPO.getAskTime());
            assessmentQuestionRecordDTO.setAnswer(assessmentQuestionRecordPO.getAnswer());
            assessmentQuestionRecordDTO.setQuestionCode(assessmentQuestionRecordPO.getQuestionCode());
            assessmentQuestionRecordDTO.setQuestionId(questionPO.getId());
            assessmentQuestionRecordDTO.setQuestion(questionPO.getQuestion());
            assessmentQuestionRecordDTO.setQuestionArrangeId(assessmentQuestionRecordPO.getQuestionArrangeId());
            assessmentQuestionRecordDTO.setSelected(Optional.ofNullable(questionArrangePOMap.get(assessmentQuestionRecordPO.getQuestionArrangeId())).map(QuestionArrangePO::getSelected).orElse(1));
            questionRecordDTOList.add(assessmentQuestionRecordDTO);
        }
        return questionRecordDTOList;
    }

    @Override
    public DeviceStateEnum getDeviceState(Long assessmentGraphRecordId) {
        return deviceService.getDeviceState(assessmentGraphRecordId);
    }

    @Override
    public Integer setFilterCutOff(Double filteringParam) {
        return deviceService.setFilterCutOff(filteringParam);
    }

    @Override
    public Long doAction(Long assessmentGraphRecordId, Integer actionType) {
        AssessmentActionPO assessmentActionPO = new AssessmentActionPO();
        assessmentActionPO.setAssessmentGraphRecordId(assessmentGraphRecordId);
        assessmentActionPO.setActionType(actionType);
        assessmentActionPO.setId(SnowflakeIdFactory.SNOW.nextId());
        assessmentActionPO.setCreateTime(System.currentTimeMillis());
        assessmentActionPO.setUpdateTime(assessmentActionPO.getCreateTime());
        assessmentActionPO.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentActionPO.setUpdateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        assessmentActionMapper.insert(assessmentActionPO);
        return assessmentActionPO.getCreateTime();
    }

    @Override
    public List<AssessmentActionPO> listAction(Long assessmentGraphRecordId) {
        return assessmentActionMapper.selectList(new LambdaQueryWrapper<AssessmentActionPO>().eq(AssessmentActionPO::getAssessmentGraphRecordId, assessmentGraphRecordId).orderByAsc(AssessmentActionPO::getId));
    }
}
