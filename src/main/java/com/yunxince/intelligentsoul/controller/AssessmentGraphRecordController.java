package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.common.util.SerialCommonUtil;
import com.yunxince.intelligentsoul.dto.GraphRecordSimpleDTO;
import com.yunxince.intelligentsoul.dto.StartQuestionDTO;
import com.yunxince.intelligentsoul.entity.dto.AssessmentQuestionRecordDTO;
import com.yunxince.intelligentsoul.entity.po.AssessmentActionPO;
import com.yunxince.intelligentsoul.entity.po.AssessmentGraphDataPO;
import com.yunxince.intelligentsoul.entity.po.AssessmentGraphRecordPO;
import com.yunxince.intelligentsoul.entity.po.PeakValleyPO;
import com.yunxince.intelligentsoul.service.IAssessmentGraphRecordService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 * 测评图谱表
 *
 * @author tsq
 * @since 2025-01-04
 */
@RestController
@RequestMapping("/v1/intelligentsoul/assessment-graph-record")
public class AssessmentGraphRecordController {


    @Resource(name = "assessmentGraphRecordServiceImpl")
    private IAssessmentGraphRecordService assessmentGraphRecordServiceImpl;


    /**
     * 测评图谱记录列表
     *
     * @param assessmentUserId 问题模板id
     * @return the r
     */
    @PostMapping("/list")
    public R<List<AssessmentGraphRecordPO>> listAssessmentGraphRecord(@RequestParam Long assessmentUserId) {
        return success(assessmentGraphRecordServiceImpl.listAssessmentGraphRecord(assessmentUserId));
    }

    /**
     * 更新测评记录备注
     *
     * @param id   主键Id
     * @param note 备注
     * @return
     */
    @PostMapping("/note")
    public R<Integer> updateAssessmentRecordNote(@RequestParam Long id, @RequestParam String note) {
        return success(assessmentGraphRecordServiceImpl.updateAssessmentRecordNote(id, note));
    }


    /**
     * 开始谈话
     *
     * @param assessmentQuestionId 所属问题id
     * @return {@link R}<{@link Long}> 测试图谱id 后续停止谈话用到参数
     */
    @PostMapping("/start/{assessmentQuestionId}")
    public R<GraphRecordSimpleDTO> startRecord(@PathVariable Long assessmentQuestionId, @RequestParam(required = false, defaultValue = "0") Integer type) {
        return success(assessmentGraphRecordServiceImpl.startRecord(assessmentQuestionId, type));
    }

    /**
     * 设备状态
     *
     * @param assessmentGraphRecordId
     * @return {@link R}<{@link Long}> 测试图谱id 后续停止谈话用到参数
     */
    @GetMapping("/{assessmentGraphRecordId}/device/state")
    public R<DeviceStateEnum> getDeviceState(@PathVariable Long assessmentGraphRecordId) {
        return success(assessmentGraphRecordServiceImpl.getDeviceState(assessmentGraphRecordId));
    }

    /**
     * 设备状态
     *
     * @return {@link R}<{@link Long}> 测试图谱id 后续停止谈话用到参数
     */
    @PutMapping("/filtering")
    public R<Integer> setFilterCutOff(@RequestParam Double filteringParam) {
        return success(assessmentGraphRecordServiceImpl.setFilterCutOff(filteringParam));
    }


    /**
     * 结束谈话
     *
     * @param assessmentGraphRecordId 图谱记录id
     * @return {@link R }<{@link Integer }>
     */
    @PostMapping("/end/{assessmentGraphRecordId}")
    public R<Long> endRecord(@PathVariable Long assessmentGraphRecordId) {
        return success(assessmentGraphRecordServiceImpl.endRecord(assessmentGraphRecordId));
    }


    /**
     * 获取测评历史数据
     *
     * @param assessmentGraphRecordId
     * @return {@link R }<{@link Integer }>
     */
    @GetMapping("/data")
    public R<AssessmentGraphDataPO> getAssessmentGraphData(@RequestParam Long assessmentGraphRecordId) {
        return success(assessmentGraphRecordServiceImpl.getAssessmentGraphData(assessmentGraphRecordId));
    }

    /**
     * 获取波峰波谷数据
     *
     * @param assessmentGraphDataId 返回历史数据的主键id
     * @return {@link R }<{@link PeakValleyPO }>
     */
    @GetMapping("/data/peak-valley")
    public R<PeakValleyPO> getAssessmentGraphDataPeakValley(@RequestParam Long assessmentGraphDataId) {
        return success(assessmentGraphRecordServiceImpl.getAssessmentGraphDataPeakValley(assessmentGraphDataId));
    }

    /**
     * 获取测评记录下的问题问题回答记录列表
     *
     * @param assessmentGraphRecordId
     * @return {@link R }<{@link Integer }>
     */
    @GetMapping("/question-record")
    public R<List<AssessmentQuestionRecordDTO>> listQuestionRecord(@RequestParam Long assessmentGraphRecordId) {
        return success(assessmentGraphRecordServiceImpl.listQuestionRecord(assessmentGraphRecordId));
    }

    /**
     * 开始问题
     *
     * @param questionArrangeId 所属编排行id
     * @param questionCode      问题编码
     * @return {@link R}<{@link Long}>
     */
    @PostMapping("/question/start")
    public R<StartQuestionDTO> startQuestion(@RequestParam Long questionArrangeId, @RequestParam String questionCode) {
        SerialCommonUtil.IS_START = true;
        return success(assessmentGraphRecordServiceImpl.startQuestion(questionArrangeId, questionCode));
    }


    /**
     * 动作记录
     *
     * @param assessmentGraphRecordId
     * @param actionType              动作类型 1 咳嗽 2 说话 3 吞咽  4 呼吸  5动作
     * @return {@link R}<{@link Integer}>
     */
    @PostMapping("/action")
    public R<Long> doAction(@RequestParam Long assessmentGraphRecordId, @RequestParam Integer actionType) {
        return success(assessmentGraphRecordServiceImpl.doAction(assessmentGraphRecordId, actionType));
    }

    @GetMapping("/action")
    public R<List<AssessmentActionPO>> listAction(@RequestParam Long assessmentGraphRecordId) {
        return success(assessmentGraphRecordServiceImpl.listAction(assessmentGraphRecordId));
    }


    /**
     * 结束问题
     *
     * @param questionAnswerRecordId 问题回答记录id
     * @return {@link R}<{@link Integer}> 结束时间
     */
    @PostMapping("/question/end")
    public R<Long> endQuestion(@RequestParam Long questionAnswerRecordId) {
        return success(assessmentGraphRecordServiceImpl.endQuestion(questionAnswerRecordId));
    }


    /**
     * 回答问题
     *
     * @param questionAnswerRecordId 问题回答记录id
     * @param answer                 是，否，默认
     * @return {@link R}<{@link Integer}> 返回回答时间
     */
    @PostMapping("/question/answer")
    public R<Long> answerQuestion(@RequestParam Long questionAnswerRecordId, @RequestParam String answer) {
        return success(assessmentGraphRecordServiceImpl.answerQuestion(questionAnswerRecordId, answer));
    }


    /**
     * 读取excel生成数据
     *
     * @return {@link R }<{@link Long }>
     */
    @PostMapping("/file")
    public R<Long> file(@RequestParam("file") MultipartFile file) {
//        try (InputStream inputStream = file.getInputStream()) {
//            List<DeviceDataExcelDTO> dataRowList = new ArrayList<>();
//            EasyExcel.read(inputStream, DeviceDataExcelDTO.class, new AnalysisEventListener<DeviceDataExcelDTO>() {
//                @Override
//                public void invoke(DeviceDataExcelDTO dataRowDTO, AnalysisContext analysisContext) {
//                    dataRowList.add(dataRowDTO);
//                }
//
//                @Override
//                public void doAfterAllAnalysed(AnalysisContext analysisContext) {
//                    // 数据读取完成后的操作
//                }
//            }).headRowNumber(4).sheet().doRead();
//
//            long assessmentGraphRecordId = SnowflakeIdFactory.SNOW.nextId();
//            long time = System.currentTimeMillis();
//            List<DeviceDataPO> dataList = new ArrayList<>();
//            for (DeviceDataExcelDTO deviceDataExcelDTO : dataRowList) {
//                DeviceDataPO deviceDataPO = new DeviceDataPO();
//                deviceDataPO.setAssessmentGraphRecordId(assessmentGraphRecordId);
//                deviceDataPO.setIr(deviceDataExcelDTO.getIr());
//                deviceDataPO.setRed(deviceDataExcelDTO.getRed());
//                deviceDataPO.setResp(deviceDataExcelDTO.getResp());
//                deviceDataPO.setMove(deviceDataExcelDTO.getMove());
//                deviceDataPO.setSkinCond(deviceDataExcelDTO.getSkinCond());
//                deviceDataPO.setSkinR(deviceDataExcelDTO.getSkinR());
//                deviceDataPO.setSkinTemp(deviceDataExcelDTO.getSkinTemp());
//                deviceDataPO.setCorrect(false);
//                deviceDataPO.setTime(time + 50);
//                deviceDataPO.setId(SnowflakeIdFactory.SNOW.nextId());
//                dataList.add(deviceDataPO);
//                if (dataList.size() > 1000) {
//                    deviceDataMapper.batchInsert(dataList);
//                    dataList.clear();
//                }
//            }
//            if (!dataList.isEmpty()) {
//                deviceDataMapper.batchInsert(dataList);
//            }
//
//            long assessmentGraphDataId = assessmentGraphRecordServiceImpl.deviceDataToGraphData(1335624704869797991L, 1335624704869797999L, assessmentGraphRecordId, false);
//
//            List<DeviceDataDTO> deviceDataList = deviceDataMapper.listDeviceData(assessmentGraphRecordId, false);
//            //找波峰波谷
//            List<Integer> respValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getResp);
//            List<Integer> respPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getResp);
//            List<Integer> skinRValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getSkinR);
//            List<Integer> skinRPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getSkinR);
//            List<Integer> skinCondValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getSkinCond);
//            List<Integer> skinCondPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getSkinCond);
//            List<Integer> skinTempValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getSkinTemp);
//            List<Integer> skinTempPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getSkinTemp);
//            List<Integer> moveValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getMove);
//            List<Integer> movePeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getMove);
//            List<Integer> redValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getRed);
//            List<Integer> redPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getRed);
//            List<Integer> irValleys = PeakValleyUtil.detectValleys(deviceDataList, 100, 20, DeviceDataDTO::getIr);
//            List<Integer> irPeaks = PeakValleyUtil.detectPeaks(deviceDataList, 100, 20, DeviceDataDTO::getIr);
//
//
//            PeakValleyDTO peakValleyDTO = new PeakValleyDTO();
//            peakValleyDTO.setRespValleys(respValleys);
//            peakValleyDTO.setRespPeaks(respPeaks);
//            peakValleyDTO.setSkinRValleys(skinRValleys);
//            peakValleyDTO.setSkinRPeaks(skinRPeaks);
//            peakValleyDTO.setSkinCondValleys(skinCondValleys);
//            peakValleyDTO.setSkinCondPeaks(skinCondPeaks);
//            peakValleyDTO.setSkinTempValleys(skinTempValleys);
//            peakValleyDTO.setSkinTempPeaks(skinTempPeaks);
//            peakValleyDTO.setMoveValleys(moveValleys);
//            peakValleyDTO.setMovePeaks(movePeaks);
//            peakValleyDTO.setRedValleys(redValleys);
//            peakValleyDTO.setRedPeaks(redPeaks);
//            peakValleyDTO.setIrValleys(irValleys);
//            peakValleyDTO.setIrPeaks(irPeaks);
//
//
//            PeakValleyPO peakValleyPO = new PeakValleyPO();
//            peakValleyPO.setId(SnowflakeIdFactory.SNOW.nextId());
//            peakValleyPO.setAssessmentGraphDataId(assessmentGraphDataId);
//            peakValleyPO.setPeakValley(JsonUtils.toJson(peakValleyDTO));
//            peakValleyPO.setUpdateTime(System.currentTimeMillis());
//            peakValleyMapper.insert(peakValleyPO);
//            return success(0L);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
        return success(0L);
    }


}
