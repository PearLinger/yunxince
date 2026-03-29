package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.BaseModel;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.dto.AssessmentUserDTO;
import com.yunxince.intelligentsoul.dto.AssessmentUserExcelDTO;
import com.yunxince.intelligentsoul.dto.DataTreeAddUserDTO;
import com.yunxince.intelligentsoul.entity.AssessmentFile;
import com.yunxince.intelligentsoul.entity.AssessmentReport;
import com.yunxince.intelligentsoul.entity.AssessmentVideo;
import com.yunxince.intelligentsoul.entity.DataTree;
import com.yunxince.intelligentsoul.entity.dto.AddAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.SyncAssessmentUserDataDTO;
import com.yunxince.intelligentsoul.entity.dto.UpdateAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.po.*;
import com.yunxince.intelligentsoul.enums.DataTreeDataTypeEnum;
import com.yunxince.intelligentsoul.enums.DataTreeTypeEnum;
import com.yunxince.intelligentsoul.mapper.*;
import com.yunxince.intelligentsoul.query.AssessmentUserQuery;
import com.yunxince.intelligentsoul.service.*;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.vo.AssessmentUserDataVO;
import com.yunxince.intelligentsoul.vo.AssessmentUserRetVO;
import com.yunxince.intelligentsoul.vo.AssessmentUserVO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory.SNOW;
import static com.yunxince.intelligentsoul.service.impl.DataTreeServiceImpl.getCode;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentUserServiceImpl extends ServiceImpl<AssessmentUserMapper, AssessmentUserPO> implements AssessmentUserService {
    @Resource
    private AssessmentReportService assessmentReportService;
    @Resource
    private AssessmentVideoService assessmentVideoService;
    @Resource
    private IAssessmentQuestionService assessmentQuestionService;
    @Resource
    private IAssessmentGraphRecordService assessmentGraphRecordService;

    @Resource
    private AssessmentUserMapper assessmentUserMapper;

    @Resource
    private AssessmentQuestionMapper assessmentQuestionMapper;

    @Resource
    private QuestionTemplateMapper questionTemplateMapper;

    @Resource
    private QuestionMapper questionMapper;

    @Resource
    private QuestionArrangeMapper questionArrangeMapper;

    @Resource
    private AssessmentGraphRecordMapper assessmentGraphRecordMapper;

    @Resource
    private AssessmentQuestionRecordMapper assessmentQuestionRecordMapper;

    @Resource
    private AssessmentFileMapper assessmentFileMapper;

    @Resource
    private PeakValleyMapper peakValleyMapper;

    @Resource
    private AssessmentGraphDataMapper assessmentGraphDataMapper;

    @Resource
    @Lazy
    private DataTreeService dataTreeService;

    @Resource
    private AssessmentFileService assessmentFileService;


    @Override
    public PageDTO<AssessmentUserVO> queryPage(PageDTO<AssessmentUserQuery> pageDTO) {
        Page<AssessmentUserPO> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<AssessmentUserPO> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page, lqw);
        return PageUtil.build(page, AssessmentUserVO.class, (source, target) -> setOther(target));
    }

    @Override
    public List<AssessmentUserVO> queryList(AssessmentUserQuery query) {
        LambdaQueryWrapper<AssessmentUserPO> lqw = getWrapper(query);
        List<AssessmentUserPO> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list, AssessmentUserVO.class, (source, target) -> setOther(target));
    }

    private void setOther(AssessmentUserVO target) {
    }

    @Override
    public AssessmentUserVO getById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentUserVO result = null;
        AssessmentUserPO record = super.getById(id);
        if (record != null) {
            result = new AssessmentUserVO();
            BeanUtil.copyProperties(record, result);
        }
        return result;
    }

    @Override
    public AssessmentUserRetVO getByDataTreeId(Long id) {
        AssessmentUserQuery query = new AssessmentUserQuery();
        query.setDataTreeId(id);
        List<AssessmentUserVO> list = this.queryList(query);
        if (list.size() > 0) {
            return BeanUtil.copyBeanProp(list.get(0), AssessmentUserRetVO.class);
        }
        return null;
    }

    @Override
    public Boolean removeByDataTreeId(Long id) {
        if (id != null) {
            assessmentFileService.removeByDataTree(id);
            return this.remove(Wrappers.<AssessmentUserPO>lambdaQuery().eq(AssessmentUserPO::getDataTreeId, id));
        }
        return false;
    }

    @Override
    public Boolean add(AssessmentUserDTO dto) {
        valParams(dto);
        AssessmentUserPO record = new AssessmentUserPO();
        BeanUtil.copyProperties(dto, record);
        record.setDeleted(0L);
        record.setCreateTime(System.currentTimeMillis());
        record.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        return this.save(record);
    }

    @Override
    public Long addUser(AddAssessmentUserDTO dto) {
        AssessmentUserDTO assessmentUserDTO = BeanUtil.copyBeanProp(dto, AssessmentUserDTO.class);
        Long dataTreeId = assessmentUserDTO.getDataTreeId();
        Long l;
        if (dto.getId() == null) {
            l = SnowflakeIdFactory.SNOW.nextId();
        } else {
            l = dto.getId();
        }
        assessmentUserDTO.setId(l);
        assessmentUserDTO.setDataTreeId(l);
        this.add(assessmentUserDTO);
        DataTreeAddUserDTO dataTreeAddUserDTO = new DataTreeAddUserDTO();
        dataTreeAddUserDTO.setDataType(DataTreeDataTypeEnum.PEOPLE.getValue());
        dataTreeAddUserDTO.setDataTreeType(DataTreeTypeEnum.project.getValue());
        dataTreeAddUserDTO.setName(dto.getName());
        dataTreeAddUserDTO.setParentId(dataTreeId);
        dataTreeAddUserDTO.setNote(dto.getNote());
        dataTreeAddUserDTO.setId(l);
        dataTreeService.addDataTreeByUser(dataTreeAddUserDTO);
        return l;
    }

    @Override
    public Boolean updateUser(UpdateAssessmentUserDTO dto) {
        if (dto == null || dto.getId() == null || dto.getDataTreeId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AssessmentUserPO assessmentUserPO = BeanUtil.copyBeanProp(dto, AssessmentUserPO.class);
        dataTreeService.updateNameAndNoteById(dto.getDataTreeId(), dto.getName(), dto.getNote());
        assessmentUserPO.setUpdateTime(System.currentTimeMillis());
        assessmentUserPO.setUpdateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        return this.updateById(assessmentUserPO);
    }

    @Override
    public Boolean updateUserName(Long dataTreeId, String name, String note) {
        if (note == null) {
            note = "";
        }
        if (StrUtil.isBlank(name) || dataTreeId == null) {
            return false;
        }
        return this.update(Wrappers.<AssessmentUserPO>lambdaUpdate()
                .set(AssessmentUserPO::getName, name)
                .set(AssessmentUserPO::getUpdateTime, System.currentTimeMillis())
                .set(AssessmentUserPO::getUpdateUserId, AuthorizationDataUtil.getRequestData().getUserId())
                .set(AssessmentUserPO::getNote, note)
                .eq(AssessmentUserPO::getDataTreeId, dataTreeId));
    }

    @Override
    public Boolean updateById(AssessmentUserDTO dto) {
        if (ObjectUtil.isNull(dto.getId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        AssessmentUserPO record = new AssessmentUserPO();
        BeanUtil.copyProperties(dto, record);
        dataTreeService.updateNameAndNoteById(dto.getId(), dto.getName(), dto.getNote());
        return this.updateById(record);
    }

    private void valParams(AssessmentUserDTO dto) {
    }

    @Override
    public Boolean removeById(Long id) {
        if (ObjectUtil.isNull(id)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return dataTreeService.removeById(id);
    }

    @Override
    public AssessmentUserDataVO getAssessmentUserDataVOByUserId(Long id) {
        if (ObjectUtil.isNull(id)) {
            return null;
        }
        AssessmentUserVO byId = this.getById(id);
        if (byId == null) {
            return null;
        }
        AssessmentUserDataVO assessmentUserDataVO = new AssessmentUserDataVO();
        assessmentUserDataVO.setName(byId.getName());
        assessmentUserDataVO.setGraphCount(assessmentGraphRecordService.countByUserId(id));
        assessmentUserDataVO.setQuestionCount(assessmentQuestionService.countByUserId(id));
        assessmentUserDataVO.setReportCount(assessmentReportService.countByUserId(id));
        assessmentUserDataVO.setVideoCount(assessmentVideoService.countByUserId(id));
        return assessmentUserDataVO;
    }

    private LambdaQueryWrapper<AssessmentUserPO> getWrapper(AssessmentUserQuery query) {
        LambdaQueryWrapper<AssessmentUserPO> lqw = new LambdaQueryWrapper<>();
        lqw.eq(AssessmentUserPO::getDeleted, 0);
        if (query != null) {
            if (query.getId() != null) {
                lqw.eq(AssessmentUserPO::getId, query.getId());
            }
            if (StrUtil.isNotEmpty(query.getName())) {
                lqw.eq(AssessmentUserPO::getName, query.getName());
            }
            if (StrUtil.isNotEmpty(query.getNote())) {
                lqw.eq(AssessmentUserPO::getNote, query.getNote());
            }
            if (StrUtil.isNotEmpty(query.getCode())) {
                lqw.eq(AssessmentUserPO::getCode, query.getCode());
            }
            if (StrUtil.isNotEmpty(query.getAlias())) {
                lqw.eq(AssessmentUserPO::getAlias, query.getAlias());
            }
            if (query.getSex() != null) {
                lqw.eq(AssessmentUserPO::getSex, query.getSex());
            }
            if (StrUtil.isNotEmpty(query.getNativePlace())) {
                lqw.eq(AssessmentUserPO::getNativePlace, query.getNativePlace());
            }
            if (query.getCertType() != null) {
                lqw.eq(AssessmentUserPO::getCertType, query.getCertType());
            }
            if (StrUtil.isNotEmpty(query.getCertCode())) {
                lqw.eq(AssessmentUserPO::getCertCode, query.getCertCode());
            }
            if (query.getAge() != null) {
                lqw.eq(AssessmentUserPO::getAge, query.getAge());
            }
            if (StrUtil.isNotEmpty(query.getAvatar())) {
                lqw.eq(AssessmentUserPO::getAvatar, query.getAvatar());
            }
            if (query.getHeight() != null) {
                lqw.eq(AssessmentUserPO::getHeight, query.getHeight());
            }
            if (query.getWeight() != null) {
                lqw.eq(AssessmentUserPO::getWeight, query.getWeight());
            }
            if (query.getPhysicalCondition() != null) {
                lqw.eq(AssessmentUserPO::getPhysicalCondition, query.getPhysicalCondition());
            }
            if (query.getConditionDesc() != null) {
                lqw.eq(AssessmentUserPO::getConditionDesc, query.getConditionDesc());
            }
            if (StrUtil.isNotEmpty(query.getCompany())) {
                lqw.eq(AssessmentUserPO::getCompany, query.getCompany());
            }
            if (StrUtil.isNotEmpty(query.getJob())) {
                lqw.eq(AssessmentUserPO::getJob, query.getJob());
            }
            if (StrUtil.isNotEmpty(query.getAddress())) {
                lqw.eq(AssessmentUserPO::getAddress, query.getAddress());
            }
            if (StrUtil.isNotEmpty(query.getGoAbroad())) {
                lqw.eq(AssessmentUserPO::getGoAbroad, query.getGoAbroad());
            }
            if (StrUtil.isNotEmpty(query.getChiefAssessmentName())) {
                lqw.eq(AssessmentUserPO::getChiefAssessmentName, query.getChiefAssessmentName());
            }
            if (StrUtil.isNotEmpty(query.getChiefAssessmentJob())) {
                lqw.eq(AssessmentUserPO::getChiefAssessmentJob, query.getChiefAssessmentJob());
            }
            if (StrUtil.isNotEmpty(query.getChiefAssessmentQualification())) {
                lqw.eq(AssessmentUserPO::getChiefAssessmentQualification, query.getChiefAssessmentQualification());
            }
            if (StrUtil.isNotEmpty(query.getChiefAssessmentQualificationCode())) {
                lqw.eq(AssessmentUserPO::getChiefAssessmentQualificationCode, query.getChiefAssessmentQualificationCode());
            }
            if (StrUtil.isNotEmpty(query.getChiefAssessmentInstitution())) {
                lqw.eq(AssessmentUserPO::getChiefAssessmentInstitution, query.getChiefAssessmentInstitution());
            }
            if (StrUtil.isNotEmpty(query.getReCheckName())) {
                lqw.eq(AssessmentUserPO::getReCheckName, query.getReCheckName());
            }
            if (StrUtil.isNotEmpty(query.getReCheckJob())) {
                lqw.eq(AssessmentUserPO::getReCheckJob, query.getReCheckJob());
            }
            if (StrUtil.isNotEmpty(query.getReCheckQualification())) {
                lqw.eq(AssessmentUserPO::getReCheckQualification, query.getReCheckQualification());
            }
            if (StrUtil.isNotEmpty(query.getReCheckQualificationCode())) {
                lqw.eq(AssessmentUserPO::getReCheckQualificationCode, query.getReCheckQualificationCode());
            }
            if (StrUtil.isNotEmpty(query.getReCheckInstitution())) {
                lqw.eq(AssessmentUserPO::getReCheckInstitution, query.getReCheckInstitution());
            }
            if (StrUtil.isNotEmpty(query.getAssessmentAddress())) {
                lqw.eq(AssessmentUserPO::getAssessmentAddress, query.getAssessmentAddress());
            }
            if (StrUtil.isNotEmpty(query.getAssessmentEnvironment())) {
                lqw.eq(AssessmentUserPO::getAssessmentEnvironment, query.getAssessmentEnvironment());
            }
            if (query.getAssessmentTime() != null) {
                lqw.eq(AssessmentUserPO::getAssessmentTime, query.getAssessmentTime());
            }
            if (StrUtil.isNotEmpty(query.getAssessmentResult())) {
                lqw.eq(AssessmentUserPO::getAssessmentResult, query.getAssessmentResult());
            }
            if (StrUtil.isNotEmpty(query.getGraphFeature())) {
                lqw.eq(AssessmentUserPO::getGraphFeature, query.getGraphFeature());
            }
            if (StrUtil.isNotEmpty(query.getAssessmentCondition())) {
                lqw.eq(AssessmentUserPO::getAssessmentCondition, query.getAssessmentCondition());
            }
            if (query.getCreateTime() != null) {
                lqw.eq(AssessmentUserPO::getCreateTime, query.getCreateTime());
            }
            if (query.getUpdateTime() != null) {
                lqw.eq(AssessmentUserPO::getUpdateTime, query.getUpdateTime());
            }
            if (query.getCreateUserId() != null) {
                lqw.eq(AssessmentUserPO::getCreateUserId, query.getCreateUserId());
            }
            if (query.getUpdateUserId() != null) {
                lqw.eq(AssessmentUserPO::getUpdateUserId, query.getUpdateUserId());
            }
            if (StrUtil.isNotEmpty(query.getSalary())) {
                lqw.eq(AssessmentUserPO::getSalary, query.getSalary());
            }
            if (query.getDataTreeId() != null) {
                lqw.eq(AssessmentUserPO::getDataTreeId, query.getDataTreeId());
            }
            if (StrUtil.isNotEmpty(query.getNation())) {
                lqw.eq(AssessmentUserPO::getNation, query.getNation());
            }
        }
        lqw.orderByDesc(AssessmentUserPO::getId);
        return lqw;
    }


    @Override
    public void updateSyncAssessmentUserData(SyncAssessmentUserDataDTO syncAssessmentUserData) {
        long assessmentUserId = syncAssessmentUserData.getAssessmentUserPO().getId();
        assessmentUserMapper.deleteById(assessmentUserId);

        assessmentFileMapper.delete(new LambdaQueryWrapper<AssessmentFile>().eq(AssessmentFile::getBusinessId, assessmentUserId));
        assessmentVideoService.remove(new LambdaQueryWrapper<AssessmentVideo>().eq(AssessmentVideo::getAssessmentUserId, assessmentUserId));
        assessmentReportService.remove(new LambdaQueryWrapper<AssessmentReport>().eq(AssessmentReport::getAssessmentUserId, assessmentUserId));

        List<AssessmentQuestionPO> oldAssessmentQuestionPOList = assessmentQuestionMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, assessmentUserId));
        assessmentQuestionMapper.delete(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, assessmentUserId));

        // 删除测评问题关联模板内容
        if (oldAssessmentQuestionPOList != null && !oldAssessmentQuestionPOList.isEmpty()) {
            List<Long> questionTemplateIdList = oldAssessmentQuestionPOList.stream().map(AssessmentQuestionPO::getQuestionTemplateId).collect(Collectors.toList());
            questionTemplateMapper.delete(new LambdaQueryWrapper<QuestionTemplatePO>().in(QuestionTemplatePO::getId, questionTemplateIdList));
            questionMapper.delete(new LambdaQueryWrapper<QuestionPO>().in(QuestionPO::getQuestionTemplateId, questionTemplateIdList));
            questionArrangeMapper.delete(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, questionTemplateIdList));
        }

        // 测评图表记录
        List<AssessmentGraphRecordPO> assessmentGraphRecordPOList = assessmentGraphRecordMapper.selectList(new LambdaQueryWrapper<AssessmentGraphRecordPO>().eq(AssessmentGraphRecordPO::getAssessmentUserId, assessmentUserId));
        assessmentGraphRecordMapper.delete(new LambdaQueryWrapper<AssessmentGraphRecordPO>().eq(AssessmentGraphRecordPO::getAssessmentUserId, assessmentUserId));

        if (assessmentGraphRecordPOList != null && !assessmentGraphRecordPOList.isEmpty()) {
            // 删除测评图表关联模板内容
            List<Long> doAssessmentQuestionTemplateIdList = assessmentGraphRecordPOList.stream().map(AssessmentGraphRecordPO::getQuestionTemplateId).collect(Collectors.toList());
            questionTemplateMapper.delete(new LambdaQueryWrapper<QuestionTemplatePO>().in(QuestionTemplatePO::getId, doAssessmentQuestionTemplateIdList));
            questionMapper.delete(new LambdaQueryWrapper<QuestionPO>().in(QuestionPO::getQuestionTemplateId, doAssessmentQuestionTemplateIdList));

            List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, doAssessmentQuestionTemplateIdList));
            questionArrangeMapper.delete(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, doAssessmentQuestionTemplateIdList));

            // 删除提问记录
            if (questionArrangePOList != null && !questionArrangePOList.isEmpty()) {
                assessmentQuestionRecordMapper.delete(new LambdaQueryWrapper<AssessmentQuestionRecordPO>().in(AssessmentQuestionRecordPO::getQuestionArrangeId, questionArrangePOList.stream().map(QuestionArrangePO::getId).collect(Collectors.toList())));
            }

            List<Long> assessmentGraphRecordIdList = assessmentGraphRecordPOList.stream().map(AssessmentGraphRecordPO::getId).collect(Collectors.toList());

            List<AssessmentGraphDataPO> assessmentGraphDataPOList = assessmentGraphDataMapper.selectList(new LambdaQueryWrapper<AssessmentGraphDataPO>().in(AssessmentGraphDataPO::getAssessmentGraphRecordId, assessmentGraphRecordIdList));
            assessmentGraphDataMapper.delete(new LambdaQueryWrapper<AssessmentGraphDataPO>().in(AssessmentGraphDataPO::getAssessmentGraphRecordId, assessmentGraphRecordIdList));
            if (assessmentGraphDataPOList != null && !assessmentGraphDataPOList.isEmpty()) {
                peakValleyMapper.delete(new LambdaQueryWrapper<PeakValleyPO>().in(PeakValleyPO::getAssessmentGraphDataId, assessmentGraphDataPOList.stream().map(AssessmentGraphDataPO::getId).collect(Collectors.toList())));
            }
        }

        //开始新增数据
        assessmentUserMapper.insert(syncAssessmentUserData.getAssessmentUserPO());

        // 插入新的AssessmentQuestionPO记录
        List<AssessmentQuestionPO> assessmentQuestionPOList = syncAssessmentUserData.getAssessmentQuestionPOList();
        if (assessmentQuestionPOList != null && !assessmentQuestionPOList.isEmpty()) {
            for (AssessmentQuestionPO assessmentQuestionPO : assessmentQuestionPOList) {
                assessmentQuestionMapper.insert(assessmentQuestionPO);
            }
        }

        // 插入新的QuestionTemplatePO记录
        List<QuestionTemplatePO> questionTemplatePOList = syncAssessmentUserData.getQuestionTemplatePOList();
        if (questionTemplatePOList != null && !questionTemplatePOList.isEmpty()) {
            for (QuestionTemplatePO questionTemplatePO : questionTemplatePOList) {
                questionTemplateMapper.insert(questionTemplatePO);
            }
        }

        // 插入新的QuestionPO记录
        List<QuestionPO> questionPOList = syncAssessmentUserData.getQuestionPOList();
        if (questionPOList != null && !questionPOList.isEmpty()) {
            for (QuestionPO questionPO : questionPOList) {
                questionMapper.insert(questionPO);
            }
        }

        // 插入新的QuestionArrangePO记录
        List<QuestionArrangePO> questionArrangePOList = syncAssessmentUserData.getQuestionArrangePOList();
        if (questionArrangePOList != null && !questionArrangePOList.isEmpty()) {
            for (QuestionArrangePO questionArrangePO : questionArrangePOList) {
                questionArrangeMapper.insert(questionArrangePO);
            }

        }

        // 插入新的QuestionTemplatePO记录
        List<QuestionTemplatePO> doAssessmentQuestionTemplatePOList = syncAssessmentUserData.getDoAssessmentQuestionTemplatePOList();
        if (doAssessmentQuestionTemplatePOList != null && !doAssessmentQuestionTemplatePOList.isEmpty()) {
            for (QuestionTemplatePO questionTemplatePO : doAssessmentQuestionTemplatePOList) {
                questionTemplateMapper.insert(questionTemplatePO);
            }
        }

        // 插入新的QuestionPO记录
        List<QuestionPO> doQuestionPOList = syncAssessmentUserData.getDoAssessmentQuestionPOList();
        if (doQuestionPOList != null && !doQuestionPOList.isEmpty()) {
            for (QuestionPO questionPO : doQuestionPOList) {
                questionMapper.insert(questionPO);
            }
        }

        // 插入新的QuestionArrangePO记录
        List<QuestionArrangePO> doQuestionArrangePOList = syncAssessmentUserData.getDoAssessmentQuestionArrangePOList();
        if (doQuestionArrangePOList != null && !doQuestionArrangePOList.isEmpty()) {
            for (QuestionArrangePO questionArrangePO : doQuestionArrangePOList) {
                questionArrangeMapper.insert(questionArrangePO);
            }

        }

        // 插入新的AssessmentGraphRecordPO记录
        List<AssessmentGraphRecordPO> newAssessmentGraphRecordPOList = syncAssessmentUserData.getAssessmentGraphRecordPOList();
        if (newAssessmentGraphRecordPOList != null && !newAssessmentGraphRecordPOList.isEmpty()) {
            for (AssessmentGraphRecordPO assessmentGraphRecordPO : newAssessmentGraphRecordPOList) {
                assessmentGraphRecordMapper.insert(assessmentGraphRecordPO);
            }
        }

        // 插入新的AssessmentGraphDataPO记录
        List<AssessmentGraphDataPO> assessmentGraphDataPOList = syncAssessmentUserData.getAssessmentGraphDataPOList();
        if (assessmentGraphDataPOList != null && !assessmentGraphDataPOList.isEmpty()) {
            for (AssessmentGraphDataPO assessmentGraphDataPO : assessmentGraphDataPOList) {
                assessmentGraphDataMapper.insert(assessmentGraphDataPO);
            }
        }

        // 插入新的波峰波谷记录
        List<PeakValleyPO> peakValleyPOList = syncAssessmentUserData.getPeakValleyPOList();
        if (peakValleyPOList != null && !peakValleyPOList.isEmpty()) {
            for (PeakValleyPO peakValleyPO : peakValleyPOList) {
                peakValleyMapper.insert(peakValleyPO);
            }
        }

        // 插入新的提问记录
        List<AssessmentQuestionRecordPO> assessmentQuestionRecordPOList = syncAssessmentUserData.getAssessmentQuestionRecordPOList();
        if (assessmentQuestionRecordPOList != null && !assessmentQuestionRecordPOList.isEmpty()) {
            for (AssessmentQuestionRecordPO assessmentQuestionRecordPO : assessmentQuestionRecordPOList) {
                assessmentQuestionRecordMapper.insert(assessmentQuestionRecordPO);
            }
        }

        // 插入新的AssessmentFile记录
        List<AssessmentFile> assessmentFileList = syncAssessmentUserData.getAssessmentFileList();
        if (assessmentFileList != null && !assessmentFileList.isEmpty()) {
            for (AssessmentFile assessmentFile : assessmentFileList) {
                assessmentFileMapper.insert(assessmentFile);
            }
        }

        // 插入新的AssessmentVideo记录
        List<AssessmentVideo> assessmentVideoList = syncAssessmentUserData.getAssessmentVideoList();
        if (assessmentVideoList != null && !assessmentVideoList.isEmpty()) {
            for (AssessmentVideo assessmentVideo : assessmentVideoList) {
                assessmentVideoService.save(assessmentVideo);
            }
        }

        // 插入新的AssessmentReport记录
        List<AssessmentReport> assessmentReportList = syncAssessmentUserData.getAssessmentReportList();
        if (assessmentReportList != null && !assessmentReportList.isEmpty()) {
            for (AssessmentReport assessmentReport : assessmentReportList) {
                assessmentReportService.save(assessmentReport);
            }
        }
    }


    @Override
    public SyncAssessmentUserDataDTO getSyncAssessmentUserData(AssessmentUserPO assessmentUserPO) {
        if (assessmentUserPO == null) {
            return null;
        }
        long assessmentUserId = assessmentUserPO.getId();
        SyncAssessmentUserDataDTO userDataPack = new SyncAssessmentUserDataDTO();
        userDataPack.setAssessmentUserPO(assessmentUserPO);
        userDataPack.setDataTreeId(assessmentUserPO.getDataTreeId());

        List<AssessmentFile> assessmentFileList = assessmentFileMapper.selectList(new LambdaQueryWrapper<AssessmentFile>().eq(AssessmentFile::getBusinessId, assessmentUserId));
        userDataPack.setAssessmentFileList(assessmentFileList);

        List<AssessmentVideo> assessmentVideoPOList = assessmentVideoService.getBaseMapper().selectList(new LambdaQueryWrapper<AssessmentVideo>().in(AssessmentVideo::getAssessmentUserId, assessmentUserId));
        userDataPack.setAssessmentVideoList(assessmentVideoPOList);

        List<AssessmentReport> assessmentReportPOList = assessmentReportService.getBaseMapper().selectList(new LambdaQueryWrapper<AssessmentReport>().in(AssessmentReport::getAssessmentUserId, assessmentUserId));
        userDataPack.setAssessmentReportList(assessmentReportPOList);

        List<AssessmentQuestionPO> assessmentQuestionPOList = assessmentQuestionMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, assessmentUserId));
        userDataPack.setAssessmentQuestionPOList(assessmentQuestionPOList);

        if (assessmentQuestionPOList != null && !assessmentQuestionPOList.isEmpty()) {
            // 问题模板, 这里和下面评测使用的模板不一样, 评测使用的模板为这里拷贝出来的
            List<Long> questionTemplateIdList = assessmentQuestionPOList.stream().map(AssessmentQuestionPO::getQuestionTemplateId).collect(Collectors.toList());

            List<QuestionTemplatePO> questionTemplatePOList = questionTemplateMapper.selectList(new LambdaQueryWrapper<QuestionTemplatePO>().in(QuestionTemplatePO::getId, questionTemplateIdList));
            userDataPack.setQuestionTemplatePOList(questionTemplatePOList);

            // 问题
            List<QuestionPO> questionPOList = questionMapper.selectList(new LambdaQueryWrapper<QuestionPO>().in(QuestionPO::getQuestionTemplateId, questionTemplateIdList));
            userDataPack.setQuestionPOList(questionPOList);

            // 问题编排
            List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, questionTemplateIdList));
            userDataPack.setQuestionArrangePOList(questionArrangePOList);
        }

        // 测评图表记录
        List<AssessmentGraphRecordPO> assessmentGraphRecordPOList = assessmentGraphRecordMapper.selectList(new LambdaQueryWrapper<AssessmentGraphRecordPO>().eq(AssessmentGraphRecordPO::getAssessmentUserId, assessmentUserId));
        userDataPack.setAssessmentGraphRecordPOList(assessmentGraphRecordPOList);
        if (assessmentGraphRecordPOList != null && !assessmentGraphRecordPOList.isEmpty()) {
            // 测评图表数据
            List<Long> assessmentGraphRecordIdList = assessmentGraphRecordPOList.stream().map(BaseModel::getId).collect(Collectors.toList());
            List<AssessmentGraphDataPO> assessmentGraphDataPOList = assessmentGraphDataMapper
                    .selectList(new LambdaQueryWrapper<AssessmentGraphDataPO>().in(AssessmentGraphDataPO::getAssessmentGraphRecordId, assessmentGraphRecordIdList));
            userDataPack.setAssessmentGraphDataPOList(assessmentGraphDataPOList);

            if (assessmentGraphDataPOList != null && !assessmentGraphDataPOList.isEmpty()) {
                // 测评波峰波谷数据
                List<Long> assessmentGraphDataIdList = assessmentGraphDataPOList.stream().map(AssessmentGraphDataPO::getId).collect(Collectors.toList());
                List<PeakValleyPO> peakValleyPOList = peakValleyMapper.selectList(new LambdaQueryWrapper<PeakValleyPO>().in(PeakValleyPO::getAssessmentGraphDataId, assessmentGraphDataIdList));
                userDataPack.setPeakValleyPOList(peakValleyPOList);
            }

            // 评测使用的模板
            List<Long> doAssessmentQuestionTemplateIdList = assessmentGraphRecordPOList.stream().map(AssessmentGraphRecordPO::getQuestionTemplateId).collect(Collectors.toList());
            List<QuestionTemplatePO> questionTemplatePOList = questionTemplateMapper.selectList(new LambdaQueryWrapper<QuestionTemplatePO>().in(QuestionTemplatePO::getId, doAssessmentQuestionTemplateIdList));
            userDataPack.setDoAssessmentQuestionTemplatePOList(questionTemplatePOList);

            // 问题
            List<QuestionPO> questionPOList = questionMapper.selectList(new LambdaQueryWrapper<QuestionPO>().in(QuestionPO::getQuestionTemplateId, doAssessmentQuestionTemplateIdList));
            userDataPack.setDoAssessmentQuestionPOList(questionPOList);

            // 问题编排
            List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, doAssessmentQuestionTemplateIdList));
            userDataPack.setDoAssessmentQuestionArrangePOList(questionArrangePOList);

            if (questionArrangePOList != null && !questionArrangePOList.isEmpty()) {
                // 提问记录
                List<Long> questionArrangeIdList = questionArrangePOList.stream().map(BaseModel::getId).collect(Collectors.toList());
                List<AssessmentQuestionRecordPO> assessmentQuestionRecordPOList = assessmentQuestionRecordMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionRecordPO>()
                        .in(AssessmentQuestionRecordPO::getQuestionArrangeId, questionArrangeIdList));
                userDataPack.setAssessmentQuestionRecordPOList(assessmentQuestionRecordPOList);
            }
        }
        return userDataPack;
    }

    @Override
    public void updateAssessmentUserUpdateTime(long assessmentUserId) {
        assessmentUserMapper.update(null, new LambdaUpdateWrapper<AssessmentUserPO>()
                .eq(AssessmentUserPO::getId, assessmentUserId).set(AssessmentUserPO::getUpdateTime, SNOW.nextId()));
    }

    @Override
    public Long generateAssessmentUserId() {
        return SNOW.nextId();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long assessmentUserId, MultipartFile file) throws IOException {
        AssessmentUserPO copiedAssessmentUser = assessmentUserMapper.selectById(assessmentUserId);
        if (copiedAssessmentUser == null) {
            throw new BizException("ASSESSMENT_USER_NOT_EXIST", "测评用户不存在");
        }
        DataTree copiedDataTree = dataTreeService.getById(assessmentUserId);
        if (copiedDataTree == null) {
            throw new BizException("DATA_TREE_NOT_EXIST", "树形结构不存在");
        }
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        List<AssessmentUserExcelDTO> list = new ArrayList<>();
        try (java.io.InputStream inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream, AssessmentUserExcelDTO.class, new PageReadListener<AssessmentUserExcelDTO>(list::addAll)).sheet().doRead();
        }
        List<AssessmentUserPO> newAssessmentUserPOList = new ArrayList<>();
        List<DataTree> newDataTreeList = new ArrayList<>();
        List<Long> newAssessmentUserIdList = new ArrayList<>();
        log.info("[COPY_ASSESSMENT_USER] 开始复制用户 ==========================================================");
        for (AssessmentUserExcelDTO assessmentUserExcelDTO : list) {
            if (assessmentUserExcelDTO.getName() == null || assessmentUserExcelDTO.getCertCode() == null || assessmentUserExcelDTO.getName().isEmpty()) {
                continue;
            }
            long userId = SNOW.nextId();
            AssessmentUserPO newAssessmentUserPO = new AssessmentUserPO();
            BeanUtil.copyProperties(copiedAssessmentUser, newAssessmentUserPO);
            newAssessmentUserPO.setId(userId);
            newAssessmentUserPO.setName(assessmentUserExcelDTO.getName());
            newAssessmentUserPO.setCertCode(assessmentUserExcelDTO.getCertCode());
            newAssessmentUserPO.setSex("男".equals(assessmentUserExcelDTO.getSex()) ? 0 : 1);
            newAssessmentUserPO.setDataTreeId(userId);
            newAssessmentUserPOList.add(newAssessmentUserPO);

            DataTree newDataTree = new DataTree();
            BeanUtil.copyProperties(copiedDataTree, newDataTree);
            newDataTree.setId(userId);
            newDataTree.setCode(getCode());
            newDataTree.setName(assessmentUserExcelDTO.getName());
            newDataTree.setPath(copiedDataTree.getPath().substring(0, copiedDataTree.getPath().lastIndexOf("/")) + "/" + userId);
            newDataTree.setPathName(copiedDataTree.getPathName().substring(0, copiedDataTree.getPathName().lastIndexOf("/")) + "/" + assessmentUserExcelDTO.getName());
            newDataTreeList.add(newDataTree);
            newAssessmentUserIdList.add(userId);
        }
        dataTreeService.saveBatch(newDataTreeList);
        saveBatch(newAssessmentUserPOList);
        assessmentQuestionService.copyAssessmentQuestion(assessmentUserId, null, newAssessmentUserIdList);
    }
}
