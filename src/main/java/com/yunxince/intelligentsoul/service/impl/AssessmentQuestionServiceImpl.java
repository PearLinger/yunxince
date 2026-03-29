package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.util.AssessmentUserUtil;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import com.yunxince.intelligentsoul.entity.po.QuestionArrangePO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import com.yunxince.intelligentsoul.mapper.AssessmentQuestionMapper;
import com.yunxince.intelligentsoul.service.IAssessmentQuestionService;
import com.yunxince.intelligentsoul.service.IQuestionArrangeService;
import com.yunxince.intelligentsoul.service.IQuestionService;
import com.yunxince.intelligentsoul.service.IQuestionTemplateService;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.common.CommonConstant.OK;
import static com.yunxince.intelligentsoul.constants.QuestionConstant.ASSESSMENT_QUESTION_TEMPLATE;
import static com.yunxince.intelligentsoul.constants.QuestionConstant.USER_CUSTOM_QUESTION_TEMPLATE;

/**
 * <p>
 * 测评问题表 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Slf4j
@Service
public class AssessmentQuestionServiceImpl extends ServiceImpl<AssessmentQuestionMapper, AssessmentQuestionPO> implements IAssessmentQuestionService {

    @Resource
    private IQuestionTemplateService questionTemplateService;

    @Resource
    private IQuestionService questionService;

    @Resource
    private IQuestionArrangeService questionArrangeService;

    @Resource
    private AssessmentQuestionMapper assessmentQuestionMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer add(Long assessmentUserId, Long questionTemplateId) {
        long newQuestionTemplateId = questionTemplateService.copyTemplate(questionTemplateId, ASSESSMENT_QUESTION_TEMPLATE);
        QuestionTemplatePO copyQuestionTemplate = questionTemplateService.getQuestionTemplate(newQuestionTemplateId);
        // 问题名称 = 问题模板名称 + 基于该模板的第几个问题
        long oneTemplateQuestionNum = assessmentQuestionMapper.selectCount(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, assessmentUserId).eq(AssessmentQuestionPO::getQuestionTemplateName, copyQuestionTemplate.getName()));
        AssessmentQuestionPO assessmentQuestionPO = getAssessmentQuestionPO(assessmentUserId, copyQuestionTemplate, oneTemplateQuestionNum);
        assessmentQuestionMapper.insert(assessmentQuestionPO);
        AssessmentUserUtil.updateAssessmentUser(assessmentUserId);
        return OK;
    }

    @Override
    public Integer updateAssessmentQuestionNote(Long id, String note) {
        return assessmentQuestionMapper.update(null, new LambdaUpdateWrapper<AssessmentQuestionPO>().set(AssessmentQuestionPO::getNote, note).eq(AssessmentQuestionPO::getId, id));
    }

    @Override
    public List<AssessmentQuestionPO> listAssessmentQuestion(Long assessmentUserId) {
        return assessmentQuestionMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, assessmentUserId).orderByAsc(AssessmentQuestionPO::getId));
    }

    @Override
    public Integer countByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        Long aLong = assessmentQuestionMapper.selectCount(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, userId));
        if (aLong == null) {
            return 0;
        }
        return aLong.intValue();
    }

    @NotNull
    private static AssessmentQuestionPO getAssessmentQuestionPO(Long assessmentUserId, QuestionTemplatePO questionTemplatePO, long oneTemplateQuestionNum) {
        String templateName = questionTemplatePO.getName();
        AssessmentQuestionPO assessmentQuestionPO = new AssessmentQuestionPO();
        assessmentQuestionPO.setAssessmentUserId(assessmentUserId);
        assessmentQuestionPO.setQuestionTemplateName(templateName);
        assessmentQuestionPO.setNote(questionTemplatePO.getNote());
        assessmentQuestionPO.setName(templateName + "_" + oneTemplateQuestionNum);
        assessmentQuestionPO.setGraphNum(0);
        assessmentQuestionPO.setQuestionTemplateId(questionTemplatePO.getId());
        assessmentQuestionPO.setCreateTime(System.currentTimeMillis());
        assessmentQuestionPO.setUpdateTime(System.currentTimeMillis());
        assessmentQuestionPO.setQuestionTemplateCode(questionTemplatePO.getCode());
        return assessmentQuestionPO;
    }

    @Override
    public Integer copy(Long assessmentQuestionId) {
        AssessmentQuestionPO assessmentQuestionPO = assessmentQuestionMapper.selectById(assessmentQuestionId);
        if (assessmentQuestionPO == null) {
            throw new BizException("ASSESSMENT_QUESTION_NOT_EXIST", "测评问题不存在");
        }
        long assessmentUserId = assessmentQuestionPO.getAssessmentUserId();
        IAssessmentQuestionService iAssessmentQuestionService = SpringUtil.getBean(IAssessmentQuestionService.class);
        if (iAssessmentQuestionService == null) {
            throw new BizException("ASSESSMENT_QUESTION_SERVICE_NOT_EXIST", "测评问题服务不存在");
        }
        iAssessmentQuestionService.add(assessmentUserId, assessmentQuestionPO.getQuestionTemplateId());
        return OK;
    }

    @Override
    public Integer saveToTemplate(Long assessmentQuestionId) {
        AssessmentQuestionPO assessmentQuestionPO = assessmentQuestionMapper.selectById(assessmentQuestionId);
        if (assessmentQuestionPO == null) {
            throw new BizException("ASSESSMENT_QUESTION_NOT_EXIST", "测评问题不存在");
        }
        questionTemplateService.copyTemplate(assessmentQuestionPO.getQuestionTemplateId(), USER_CUSTOM_QUESTION_TEMPLATE);
        return OK;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer delete(Long id) {
        AssessmentQuestionPO assessmentQuestionPO = assessmentQuestionMapper.selectById(id);
        if (assessmentQuestionPO == null) {
            throw new BizException("ASSESSMENT_QUESTION_NOT_EXIST", "测评问题不存在");
        }
        questionTemplateService.deleteQuestionTemplate(assessmentQuestionPO.getQuestionTemplateId());
        return assessmentQuestionMapper.deleteById(id);
    }

    @Override
    public void copyAssessmentQuestion(Long copiedAssessmentUserId, Long assessmentQuestionId, List<Long> newAssessmentUserIdList) {
        log.info("[COPY_ASSESSMENT_QUESTION] 开始复制测评问题 ==========================================================");
        if (CollUtil.isEmpty(newAssessmentUserIdList)) {
            return;
        }
        List<AssessmentQuestionPO> copiedAssessmentQuestionList = assessmentQuestionMapper.selectList(new LambdaQueryWrapper<AssessmentQuestionPO>().eq(AssessmentQuestionPO::getAssessmentUserId, copiedAssessmentUserId));
        if (copiedAssessmentQuestionList.isEmpty()) {
            return;
        }
        List<Long> copiedQuestionTemplateIds = copiedAssessmentQuestionList.stream().map(AssessmentQuestionPO::getQuestionTemplateId).collect(Collectors.toList());
        List<QuestionTemplatePO> copiedTemplatePOList = questionTemplateService.listByIds(copiedQuestionTemplateIds);
        Map<Long, QuestionTemplatePO> templatePOMap = copiedTemplatePOList.stream()
                .collect(Collectors.toMap(QuestionTemplatePO::getId, Function.identity()));


        List<QuestionPO> copiedQuestionPOList = questionService.list(new LambdaQueryWrapper<QuestionPO>().in(QuestionPO::getQuestionTemplateId, copiedQuestionTemplateIds));
        List<QuestionArrangePO> copiedQuestionArrangePOList = questionArrangeService.list(new LambdaQueryWrapper<QuestionArrangePO>().in(QuestionArrangePO::getQuestionTemplateId, copiedQuestionTemplateIds));


        List<AssessmentQuestionPO> newAssessmentQuestionPOList = new ArrayList<>();
        List<QuestionTemplatePO> newQuestionTemplatePOList = new ArrayList<>();
        List<QuestionPO> newQuestionPOList = new ArrayList<>();
        List<QuestionArrangePO> newQuestionArrangePOList = new ArrayList<>();

        for (Long newAssessmentUserId : newAssessmentUserIdList) {
            for (AssessmentQuestionPO copiedAssessmentQuestionPO : copiedAssessmentQuestionList) {
                if (assessmentQuestionId != null && !copiedAssessmentQuestionPO.getId().equals(assessmentQuestionId)) {
                    continue;
                }
                AssessmentQuestionPO newAssessmentQuestionPO = new AssessmentQuestionPO();

                long newQuestionTemplateId = SnowflakeIdFactory.SNOW.nextId();
                BeanUtil.copyProperties(copiedAssessmentQuestionPO, newAssessmentQuestionPO);
                newAssessmentQuestionPO.setId(SnowflakeIdFactory.SNOW.nextId());
                newAssessmentQuestionPO.setAssessmentUserId(newAssessmentUserId);
                newAssessmentQuestionPO.setQuestionTemplateId(newQuestionTemplateId);
                newAssessmentQuestionPOList.add(newAssessmentQuestionPO);

                QuestionTemplatePO copiedQuestionTemplatePO = templatePOMap.get(copiedAssessmentQuestionPO.getQuestionTemplateId());
                if (copiedQuestionTemplatePO == null) {
                    continue;
                }
                //复制模板
                QuestionTemplatePO newQuestionTemplatePO = new QuestionTemplatePO();
                BeanUtil.copyProperties(copiedQuestionTemplatePO, newQuestionTemplatePO);
                newQuestionTemplatePO.setId(newQuestionTemplateId);
                newQuestionTemplatePOList.add(newQuestionTemplatePO);

                //复制编排
                for (QuestionArrangePO copiedQuestionArrangePO : copiedQuestionArrangePOList) {
                    if (!copiedAssessmentQuestionPO.getQuestionTemplateId().equals(copiedQuestionArrangePO.getQuestionTemplateId())) {
                        continue;
                    }
                    QuestionArrangePO newQuestionArrangePO = new QuestionArrangePO();
                    BeanUtil.copyProperties(copiedQuestionArrangePO, newQuestionArrangePO);
                    newQuestionArrangePO.setId(SnowflakeIdFactory.SNOW.nextId());
                    newQuestionArrangePO.setQuestionTemplateId(newQuestionTemplateId);
                    newQuestionArrangePOList.add(newQuestionArrangePO);
                }
                //复制问题
                for (QuestionPO copiedQuestionPO : copiedQuestionPOList) {
                    if (!copiedAssessmentQuestionPO.getQuestionTemplateId().equals(copiedQuestionPO.getQuestionTemplateId())) {
                        continue;
                    }
                    QuestionPO newQuestionPO = new QuestionPO();
                    BeanUtil.copyProperties(copiedQuestionPO, newQuestionPO);
                    newQuestionPO.setId(SnowflakeIdFactory.SNOW.nextId());
                    newQuestionPO.setQuestionTemplateId(newQuestionTemplateId);
                    newQuestionPOList.add(newQuestionPO);
                }
            }
        }
        saveBatch(newAssessmentQuestionPOList);
        questionTemplateService.saveBatch(newQuestionTemplatePOList);
        questionArrangeService.saveBatch(newQuestionArrangePOList);
        questionService.saveBatch(newQuestionPOList);
        log.info("[COPY_ASSESSMENT_QUESTION] 结束复制测评问题 ==========================================================");
    }
}
