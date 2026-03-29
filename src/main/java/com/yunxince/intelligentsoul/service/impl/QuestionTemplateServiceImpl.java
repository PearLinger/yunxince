package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yunxince.intelligentsoul.arrange.IArrangeStrategy;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.dto.QuestionVoiceDTO;
import com.yunxince.intelligentsoul.entity.dto.*;
import com.yunxince.intelligentsoul.entity.po.*;
import com.yunxince.intelligentsoul.event.FileDeleteEventPublisher;
import com.yunxince.intelligentsoul.mapper.QuestionArrangeMapper;
import com.yunxince.intelligentsoul.mapper.QuestionMapper;
import com.yunxince.intelligentsoul.mapper.QuestionTemplateMapper;
import com.yunxince.intelligentsoul.service.*;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.common.CommonConstant.OK;
import static com.yunxince.intelligentsoul.constants.QuestionConstant.*;

/**
 * <p>
 * 问题模板表 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Service
public class QuestionTemplateServiceImpl extends ServiceImpl<QuestionTemplateMapper, QuestionTemplatePO> implements IQuestionTemplateService {

    @Resource
    private QuestionTemplateMapper questionTemplateMapper;

    @Resource
    private QuestionMapper questionMapper;

    @Resource
    private IQuestionService questionService;

    @Resource
    private QuestionArrangeMapper questionArrangeMapper;


    @Resource
    private IConfigService configService;

    @Resource
    private EmotivoiceService emotivoiceService;

    @Resource
    FileDeleteEventPublisher fileDeleteEventPublisher;

    @Resource
    @Lazy
    IQuestionArrangeService iQuestionArrangeService;



    @Override
    public QuestionTemplateDetailDTO getQuestionTemplateDetail(Long questionTemplateId) {
        QuestionTemplatePO questionTemplatePO = questionTemplateMapper.selectById(questionTemplateId);
        if (questionTemplatePO == null) {
            throw new BizException("NOT_EXIST", "模板不存在");
        }
        QuestionTemplateDetailDTO questionTemplateDetailDTO = new QuestionTemplateDetailDTO();
        questionTemplateDetailDTO.setQuestionTemplateId(questionTemplateId);
        List<QuestionPO> questionPOList = questionMapper.selectList(new LambdaUpdateWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateId).orderByAsc(QuestionPO::getSort));

        questionTemplateDetailDTO.setQuestionTemplateId(questionTemplateId);
        questionTemplateDetailDTO.setQuestionDTOList(BeanUtil.convertList(questionPOList, QuestionDTO::toDTO));

        List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaUpdateWrapper<QuestionArrangePO>().eq(QuestionArrangePO::getQuestionTemplateId, questionTemplateId).orderByAsc(QuestionArrangePO::getSort));
        questionTemplateDetailDTO.setQuestionArrangeDTOList(BeanUtil.convertList(questionArrangePOList, QuestionArrangeDTO::toDTO));
        questionTemplateDetailDTO.setAnnouncer(questionTemplatePO.getAnnouncer());
        return questionTemplateDetailDTO;
    }

    @Override
    public List<QuestionTemplatePO> listQuestionTemplate() {
        return questionTemplateMapper.selectList(new LambdaUpdateWrapper<QuestionTemplatePO>().le(QuestionTemplatePO::getType, USER_CUSTOM_QUESTION_TEMPLATE).orderByAsc(QuestionTemplatePO::getSort));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer updateQuestionTemplate(QuestionTemplateDTO questionTemplate) {
        if (StringUtils.isNotEmpty(questionTemplate.getName()) && StringUtils.isNotEmpty(questionTemplate.getNote()) && questionTemplate.getSort() == null) {
            throw new BizException("UPDATE_NOT_EMPTY", "更新项为空");
        }

        if (StringUtils.isNotEmpty(questionTemplate.getName())) {
            QuestionTemplatePO questionTemplatePO = questionTemplateMapper.selectOne(new LambdaQueryWrapper<QuestionTemplatePO>().eq(QuestionTemplatePO::getName, questionTemplate.getName()).last("LIMIT 1"));
            if (questionTemplatePO != null && !questionTemplatePO.getId().equals(questionTemplate.getId())) {
                throw new BizException("NAME_EXIST", "模板名称已存在");
            }
        }
        if (questionTemplate.getSort() != null && !questionTemplate.getSort().isEmpty()) {
            for (QuestionTemplateDTO.QuestionTemplateOrderDTO questionTemplateOrderDTO : questionTemplate.getSort()) {
                LambdaUpdateWrapper<QuestionTemplatePO> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(QuestionTemplatePO::getId, questionTemplateOrderDTO.getId());
                updateWrapper.set(QuestionTemplatePO::getSort, questionTemplateOrderDTO.getSort());
                questionTemplateMapper.update(null, updateWrapper);
            }
        }
        LambdaUpdateWrapper<QuestionTemplatePO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(QuestionTemplatePO::getId, questionTemplate.getId());
        updateWrapper.set(questionTemplate.getName() != null, QuestionTemplatePO::getName, questionTemplate.getName());
        updateWrapper.set(questionTemplate.getNote() != null, QuestionTemplatePO::getNote, questionTemplate.getNote());
        questionTemplateMapper.update(null, updateWrapper);
        return OK;
    }

    @Override
    public Integer deleteQuestionTemplate(Long questionTemplateId) {
        // 先删除问题
        questionMapper.delete(new LambdaUpdateWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateId));
        questionArrangeMapper.delete(new LambdaUpdateWrapper<QuestionArrangePO>().eq(QuestionArrangePO::getQuestionTemplateId, questionTemplateId));
        return questionTemplateMapper.deleteById(questionTemplateId);
    }

    @Transactional
    @Override
    public Integer updateQuestionTemplateContent(QuestionTemplateDetailDTO questionTemplateDetailDTO) {
        QuestionTemplatePO questionTemplatePO = questionTemplateMapper.selectById(questionTemplateDetailDTO.getQuestionTemplateId());
        if (questionTemplatePO == null) {
            throw new BizException("NOT_EXIST", "模板不存在");
        }
        if (COPY_QUESTION_TEMPLATE.equals(questionTemplatePO.getType())) {
            throw new BizException("NOT_ALLOW", "备份模板不允许修改");
        }
        // 校验是否符合题目模板规范
        checkQuestionTemplate(questionTemplatePO.getCode(), questionTemplateDetailDTO);
        List<QuestionDTO> questionDTOList = questionTemplateDetailDTO.getQuestionDTOList();
        deleteMp3File(questionDTOList, questionTemplateDetailDTO.getQuestionTemplateId());
        questionService.remove(new LambdaUpdateWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateDetailDTO.getQuestionTemplateId()));
        questionArrangeMapper.delete(new LambdaUpdateWrapper<QuestionArrangePO>().eq(QuestionArrangePO::getQuestionTemplateId, questionTemplateDetailDTO.getQuestionTemplateId()));

        List<QuestionPO> insertQuestionPOList = new ArrayList<>();
        for (QuestionDTO questionDTO : questionDTOList) {
            if (questionDTO.getId() != null) {
                if (Long.valueOf("0").equals(questionDTO.getId())) {
                    questionDTO.setId(SnowflakeIdFactory.SNOW.nextId());
                }
                //保持原有id 因为mp3文件路径依赖此主键id
                insertQuestionPOList.add(QuestionDTO.toUpdatePO(questionTemplateDetailDTO.getQuestionTemplateId(), questionDTO));
            } else {
                insertQuestionPOList.add(QuestionDTO.toPO(questionTemplateDetailDTO.getQuestionTemplateId(), questionDTO));
            }

        }
        if (CollUtil.isNotEmpty(insertQuestionPOList)) {
            questionService.saveBatch(insertQuestionPOList);
        }

        if(questionTemplateDetailDTO.getQuestionArrangeDTOList() != null){
            for (QuestionArrangeDTO questionArrangeDTO : questionTemplateDetailDTO.getQuestionArrangeDTOList()){
                questionArrangeMapper.insert(QuestionArrangeDTO.toPO(questionTemplateDetailDTO.getQuestionTemplateId(), questionArrangeDTO));
            }
        }

        // 修改问题数目
        LambdaUpdateWrapper<QuestionTemplatePO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(QuestionTemplatePO::getId, questionTemplateDetailDTO.getQuestionTemplateId());
        updateWrapper.set(QuestionTemplatePO::getNum, Optional.ofNullable(questionTemplateDetailDTO.getQuestionDTOList()).map(List::size).orElse(0));
        Optional.ofNullable(questionTemplateDetailDTO.getAnnouncer()).ifPresent(announcer -> updateWrapper.set(QuestionTemplatePO::getAnnouncer,announcer));
        questionTemplateMapper.update(null, updateWrapper);
        return OK;
    }


    /**
     * 校验是否符合题目模板规范
     *
     * @param questionTemplateCode
     * @param questionTemplateDetailDTO
     */
    public void checkQuestionTemplate(String questionTemplateCode, QuestionTemplateDetailDTO questionTemplateDetailDTO) {
        List<QuestionDTO> questionDTOList = questionTemplateDetailDTO.getQuestionDTOList();
        List<String> questionTypeList = QUESTION_TYPE_MAP.get(questionTemplateCode);
        for (QuestionDTO questionDTO : questionDTOList) {
            boolean isCheck = false;
            for (String codePre : questionTypeList) {
                String questionCode = questionDTO.getCode();
                if (StringUtils.isEmpty(questionCode)) {
                    throw new BizException("QUESTION_CODE_NOT_NULL", "问题编码不能为控");
                }
                if (questionCode.startsWith(codePre)) {
                    String tempCode = questionCode.replaceFirst(codePre, "");
                    if (tempCode.isEmpty() || NumberUtils.isDigits(tempCode)) {
                        isCheck = true;
                        break;
                    }
                }
            }
            if (!isCheck) {
                throw new BizException("QUESTION_TEMPLATE_ERROR", questionTemplateCode + "模板只能包含以下类型题目：" + String.join(",", questionTypeList));
            }
        }
    }

    private void deleteMp3File(List<QuestionDTO> questionDTOList, Long questionTemplateId) {
        List<QuestionPO> questionPOS = questionMapper.selectList(new LambdaUpdateWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateId));
        if (CollUtil.isEmpty(questionDTOList)) {
            if (CollUtil.isNotEmpty(questionPOS)) {
                for (QuestionPO questionPO : questionPOS) {
                    if (StrUtil.isNotBlank(questionPO.getVoicePath())) {
                        fileDeleteEventPublisher.publishFileDeleteEvent(questionPO.getVoicePath());
                    }
                }
            }
        } else {
            if (CollUtil.isEmpty(questionPOS)) {
                return;
            }
            //求差集找出需要删除的
            List<QuestionPO> needDeleteList =
                    questionPOS.stream().filter(questionPO -> questionDTOList.stream().noneMatch(questionDTO -> questionPO.getId().equals(questionDTO.getId()))).collect(Collectors.toList());
            if (CollUtil.isEmpty(needDeleteList)) {
                return;
            }
            for (QuestionPO questionPO : needDeleteList) {
                if (StrUtil.isNotBlank(questionPO.getVoicePath())) {
                    fileDeleteEventPublisher.publishFileDeleteEvent(questionPO.getVoicePath());
                }
            }
        }


    }


    public void generateArrange(String name, QuestionTemplateDetailDTO questionTemplateDetailDTO) {

    }

    @Transactional
    @Override
    public Long copyTemplate(Long questionTemplateId, Integer type) {
        QuestionTemplatePO questionTemplatePO = questionTemplateMapper.selectById(questionTemplateId);
        QuestionTemplatePO maxSort = questionTemplateMapper.selectOne(new LambdaUpdateWrapper<QuestionTemplatePO>().orderByDesc(QuestionTemplatePO::getSort).last("limit 1"));
        if (questionTemplatePO == null) {
            throw new BizException("NOT_EXIST", "模板不存在");
        }
        List<QuestionPO> questionPOList = questionMapper.selectList(new LambdaQueryWrapper<QuestionPO>().eq(QuestionPO::getQuestionTemplateId, questionTemplateId));
        QuestionTemplatePO newQuestionTemplatePO = QuestionTemplateDTO.copyQuestionTemplate(questionTemplatePO, type, maxSort);
        questionTemplateMapper.insert(newQuestionTemplatePO);
        for (QuestionPO questionPO : questionPOList) {
            questionPO.setId(SnowflakeIdFactory.SNOW.nextId());
            questionPO.setQuestionTemplateId(newQuestionTemplatePO.getId());
            questionMapper.insert(questionPO);
        }


        if(Objects.equals(type, USER_CUSTOM_QUESTION_TEMPLATE) || Objects.equals(type, COPY_QUESTION_TEMPLATE)){
            // 直接复制
            List<QuestionArrangePO> questionArrangePOList = questionArrangeMapper.selectList(new LambdaQueryWrapper<QuestionArrangePO>().eq(QuestionArrangePO::getQuestionTemplateId, questionTemplateId));
            for (QuestionArrangePO questionArrangePO : questionArrangePOList){
                questionArrangePO.setQuestionTemplateId(newQuestionTemplatePO.getId());
                questionArrangePO.setId(SnowflakeIdFactory.SNOW.nextId());
                questionArrangeMapper.insert(questionArrangePO);
            }
            return newQuestionTemplatePO.getId();
        }

        IArrangeStrategy iArrangeStrategy = IArrangeStrategy.map.get(questionTemplatePO.getCode());
        if (iArrangeStrategy == null) {
            iArrangeStrategy = IArrangeStrategy.STIM_STRATEGY;
        }
        List<QuestionArrangeDTO> questionArrangeDTOList = iArrangeStrategy.arrange(questionPOList);
        for (QuestionArrangeDTO questionArrangeDTO : questionArrangeDTOList) {
            QuestionArrangePO questionArrangePO = QuestionArrangeDTO.toPO(newQuestionTemplatePO.getId(), questionArrangeDTO);
            questionArrangeMapper.insert(questionArrangePO);
        }
        return newQuestionTemplatePO.getId();
    }

    @Override
    public QuestionTemplatePO getQuestionTemplate(Long questionTemplateId) {
        return questionTemplateMapper.selectById(questionTemplateId);
    }


    @Override
    public List<QuestionTypePO> listQuestionType() {
        ConfigPO configPO = configService.getConfig("QUESTION_TYPE_LIST");
        if (configPO == null || configPO.getConfigValue() == null) {
            return new ArrayList<>();
        }
        return JsonUtils.fromJson(configPO.getConfigValue(), new TypeReference<List<QuestionTypePO>>() {
        });
    }

    @Override
    public List<List<QuestionAndArrangeDTO>> listQuestionTemplateDetail(Long questionTemplateId) {
        QuestionTemplateDetailDTO questionTemplateDetailDTO = this.getQuestionTemplateDetail(questionTemplateId);

        List<QuestionArrangeDTO> questionArrangeDTOList = questionTemplateDetailDTO.getQuestionArrangeDTOList();
        // 筛选出未被选中的 QuestionArrangeDTO 对象，并按照 sort 字段排序
        List<QuestionArrangeDTO> unselectedSortedDTOs = questionArrangeDTOList.stream()
                .filter(dto -> dto.getSelected() != 0) // 假设 0 表示未选中
                .sorted(Comparator.comparingInt(QuestionArrangeDTO::getSort))
                .collect(Collectors.toList());
        if (unselectedSortedDTOs.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, QuestionDTO> questionDTOMap = questionTemplateDetailDTO.getQuestionDTOList().stream().collect(Collectors.toMap(QuestionDTO::getCode, dto -> dto));
        List<List<QuestionAndArrangeDTO>> result = new ArrayList<>();
        for (QuestionArrangeDTO dto : unselectedSortedDTOs) {
            List<QuestionAndArrangeDTO> questionAndArrangeDTOList = new ArrayList<>();
            if (dto.getQuestionCodes() == null) {
                continue;
            }
            String[] codes = dto.getQuestionCodes().split(",");
            for (String code : codes) {
                if ("_".equals(code)) {
                    continue;
                }
                QuestionDTO questionDTO1 = questionDTOMap.get(code);
                if (questionDTO1 == null) {
                    continue;
                }
                QuestionAndArrangeDTO questionAndArrangeDTO = QuestionAndArrangeDTO.toDTO(questionDTO1, dto.getId());
                questionAndArrangeDTOList.add(questionAndArrangeDTO);
            }
            result.add(questionAndArrangeDTOList);
        }
        return result;
    }

    @Override
    public QuestionTextTransferMp3VO getVoice(QuestionVoiceDTO dto) {
        return emotivoiceService.getTextTransferMp3(dto);
    }


}
