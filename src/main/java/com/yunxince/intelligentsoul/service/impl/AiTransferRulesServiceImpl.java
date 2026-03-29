package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.ResultCode;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.context.AiTransferRulesContext;
import com.yunxince.intelligentsoul.dto.*;
import com.yunxince.intelligentsoul.entity.AiTransferRules;
import com.yunxince.intelligentsoul.enums.AiTransferRuleEnum;
import com.yunxince.intelligentsoul.enums.AiTransferStatusEnum;
import com.yunxince.intelligentsoul.mapper.AiTransferRulesMapper;
import com.yunxince.intelligentsoul.service.AiTransferRulesService;
import com.yunxince.intelligentsoul.service.EmotivoiceService;
import com.yunxince.intelligentsoul.service.SensevoiceService;
import com.yunxince.intelligentsoul.vo.AiTransferRulesMp3VO;
import com.yunxince.intelligentsoul.vo.AiTransferRulesVO;
import com.yunxince.intelligentsoul.query.AiTransferRulesQuery;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.yunxince.intelligentsoul.utils.PageUtil;
import com.yunxince.intelligentsoul.utils.BeanUtil;
import cn.hutool.core.util.StrUtil;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yangyi
 * @since 2025-04-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTransferRulesServiceImpl extends ServiceImpl<AiTransferRulesMapper, AiTransferRules> implements AiTransferRulesService {

    @Resource
    AiTransferRulesContext context;

    @Resource
    SensevoiceService sensevoiceService;

    @Resource
    EmotivoiceService emotivoiceService;

	@Override
    public PageDTO<AiTransferRulesVO> queryPage(PageDTO<AiTransferRulesQuery> pageDTO) {
        Page<AiTransferRules> page = PageUtil.query(pageDTO);
        LambdaQueryWrapper<AiTransferRules> lqw = getWrapper(pageDTO.getSearch());

        page = this.page(page,lqw);
        return PageUtil.build(page, AiTransferRulesVO.class,(source,target) -> setOther(target));
    }

    @Override
    public List<AiTransferRulesVO> queryList(AiTransferRulesQuery query) {
        LambdaQueryWrapper<AiTransferRules> lqw = getWrapper(query);
        List<AiTransferRules> list = this.list(lqw);
        return BeanUtil.copyListAndOperator(list,AiTransferRulesVO.class,(source, target) -> setOther(target));
    }

    private void setOther(AiTransferRulesVO target) {
    }

    @Override
    public AiTransferRulesVO getByRefId(Long refId){
        if (ObjectUtil.isNull(refId)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AiTransferRulesVO result = null;
        AiTransferRules record = super.getById(refId);
        if(record != null){
            result = new AiTransferRulesVO();
            BeanUtil.copyProperties(record,result);
        }
        return result;
    }

    @Override
    public Boolean add(AiTransferRulesDTO dto){
        valParams(dto);
        AiTransferRules record = new AiTransferRules();
        BeanUtil.copyProperties(dto,record);
        return this.save(record);
    }

    @Override
    public Boolean updateByRefId(AiTransferRulesDTO dto){
        if(ObjectUtil.isNull(dto.getRefId())){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        valParams(dto);
        AiTransferRules record = new AiTransferRules();
        BeanUtil.copyProperties(dto,record);
        return this.updateById(record);
    }

    private void valParams(AiTransferRulesDTO dto){
    }

    @Override
    public Boolean removeByRefId(Long refId){
        if (ObjectUtil.isNull(refId)){
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        return super.removeById(refId);
    }

    @Override
    public AiQuestionDTO getAiTransferRulesDTO(String businessId,String businessType) {
        if (StrUtil.isBlank(businessType) || StrUtil.isBlank(businessId)) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AiTransferRulesQuery aiTransferRulesQuery = new AiTransferRulesQuery();
        aiTransferRulesQuery.setBusinessType(businessType);
        aiTransferRulesQuery.setRefId(AuthorizationDataUtil.getRequestData().getUid());
        aiTransferRulesQuery.setStatus(AiTransferStatusEnum.SELECTED.getStatus()+"");
        List<AiTransferRulesVO> aiTransferRulesVOS = this.queryList(aiTransferRulesQuery);
        if (CollUtil.isEmpty(aiTransferRulesVOS)) {
            return null;
        }
        List<AiTransferRulesDataDTO> aiTransferRulesDataDTOS = BeanUtil.copyList(aiTransferRulesVOS,AiTransferRulesDataDTO.class);
        AiTransferRulesDataDTO aiTransferRulesDataDTO = AiTransferRulesDataDTO.buildLinkedList(aiTransferRulesDataDTOS);
        AiTransferRuleContextDTO aiTransferRuleContextDTO = new AiTransferRuleContextDTO();
        aiTransferRuleContextDTO.setFirst(aiTransferRulesDataDTO);
        aiTransferRuleContextDTO.setBusinessId(businessId);
        aiTransferRuleContextDTO.setStartTime(System.currentTimeMillis());
        context.getCacheAiTransferRule().put(businessId, aiTransferRuleContextDTO);
        AiQuestionDTO aiQuestionDTO = new AiQuestionDTO();
        aiQuestionDTO.setQuestion(aiTransferRulesDataDTO.getBusinessNote());
        aiQuestionDTO.setAnswer(aiTransferRulesDataDTO.getBusinessValue());
        aiQuestionDTO.setBusinessType(aiTransferRulesDataDTO.getBusinessType());
        aiQuestionDTO.setId(aiTransferRulesDataDTO.getId());
        aiQuestionDTO.setRank(aiTransferRulesDataDTO.getRank());
        aiQuestionDTO.setMpePath(aiTransferRulesDataDTO.getMp3Path());
        aiQuestionDTO.setMp3Duration(aiTransferRulesDataDTO.getMp3Duration());
        return aiQuestionDTO;
    }

    @Override
    public AiTransferRulesDTO getNextAiTransferRulesDTO(AiTransferRulesQuestionDTO questionDTO) {
        if (questionDTO == null || questionDTO.getId() == null || StrUtil.isBlank(questionDTO.getQuestionTemplateId())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AiTransferRuleContextDTO aiTransferRuleContextDTO = context.getCacheAiTransferRule().getIfPresent(questionDTO.getQuestionTemplateId());
        if (aiTransferRuleContextDTO == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AiTransferRulesDataDTO first = aiTransferRuleContextDTO.getFirst();
        String answerMp3Path = questionDTO.getAnswerMp3Path();
        String answer = null;
        if (StrUtil.isNotEmpty(answerMp3Path)) {
            answer = sensevoiceService.getVoiceTransferText(answerMp3Path);
        }
        return getNextAiTransferRulesDTO(first,questionDTO,answer,answerMp3Path);
    }

    @Override
    public AiTransferRulesQuestionResultDTO getAiTransferRulesQuestionResultDTO(AiTransferRulesQuestionDTO questionDTO) {
        AiTransferRulesDTO nextAiTransferRulesDTO = getNextAiTransferRulesDTO(questionDTO);
        if (nextAiTransferRulesDTO == null) {
            return null;
        }
        AiTransferRulesQuestionResultDTO ret = BeanUtil.copyBeanProp(nextAiTransferRulesDTO,AiTransferRulesQuestionResultDTO.class);
        ret.setQuestion(nextAiTransferRulesDTO.getBusinessNote());
        ret.setAnswer(nextAiTransferRulesDTO.getBusinessValue());
        return ret;
    }

    AiTransferRulesDTO getNextAiTransferRulesDTO(AiTransferRulesDataDTO first,AiTransferRulesQuestionDTO dto,String answer,String answerMp3Path) {
        AiTransferRulesDTO result = null;
        int countError = 300;
        for (; ; ) {
            countError = countError - 1;
            if (countError <= 0) {
                return null;
            }
            Long id = first.getId();
            if (dto.getId().equals(id)) {
                String businessValue = first.getBusinessValue();
                result = new AiTransferRulesDTO();
                result.setMp3Answer(answer);
                result.setAnswerMp3Path(answerMp3Path);
                first.setAnswerMp3Path(answerMp3Path);
                first.setMp3Answer(answer);
                if (businessValue.equals(removePunctuation(answer))) {
                    AiTransferRulesDataDTO son = first.getSon();
                    if (son == null) {
                        return null;
                    }
                    BeanUtil.copyProperties(son,result);
                } else {
                    BeanUtil.copyProperties(first,result);
                    if (!StrUtil.isBlank(answer)) {
                        result.setAnswerStatus(false);
                    }
                }
                return result;
            } else {
                first = first.getSon();
                if (first == null) {
                    return null;
                }
            }
        }
    }


    public static String removePunctuation(String input) {
        // 使用 \\p{P} 匹配所有标点符号
        return Pattern.compile("\\p{P}").matcher(input).replaceAll("");
    }



    private LambdaQueryWrapper<AiTransferRules> getWrapper(AiTransferRulesQuery query) {
        LambdaQueryWrapper<AiTransferRules> lqw = new LambdaQueryWrapper<>();
        if (query != null) {
            if(query.getId() != null){
                lqw.eq(AiTransferRules::getId, query.getId());
            }
            if(StrUtil.isNotEmpty(query.getBusinessType())){
                lqw.eq(AiTransferRules::getBusinessType, query.getBusinessType());
            }
            if(StrUtil.isNotEmpty(query.getBusinessValue())){
                lqw.eq(AiTransferRules::getBusinessValue, query.getBusinessValue());
            }
            if(StrUtil.isNotEmpty(query.getRefId())){
                lqw.eq(AiTransferRules::getRefId, query.getRefId());
            }
            if(query.getCreateTime() != null){
                lqw.eq(AiTransferRules::getCreateTime, query.getCreateTime());
            }
            if(query.getUpdateTime() != null){
                lqw.eq(AiTransferRules::getUpdateTime, query.getUpdateTime());
            }
            if(query.getCreateUserId() != null){
                lqw.eq(AiTransferRules::getCreateUserId, query.getCreateUserId());
            }
            if(query.getUpdateUserId() != null){
                lqw.eq(AiTransferRules::getUpdateUserId, query.getUpdateUserId());
            }
            if(StrUtil.isNotEmpty(query.getBusinessNote())){
                lqw.eq(AiTransferRules::getBusinessNote, query.getBusinessNote());
            }
            if(query.getParentId() != null){
                lqw.eq(AiTransferRules::getParentId, query.getParentId());
            }
            if (query.getSonId() != null) {
                lqw.eq(AiTransferRules::getSonId, query.getSonId());
            }
            if (query.getRank() != null) {
                lqw.eq(AiTransferRules::getRank, query.getRank());
            }
            if (query.getMp3Path() != null) {
                lqw.eq(AiTransferRules::getMp3Path, query.getMp3Path());
            }
            if (query.getMp3Duration() != null) {
                lqw.eq(AiTransferRules::getMp3Duration, query.getMp3Duration());
            }
            if (query.getStatus() != null) {
                lqw.eq(AiTransferRules::getStatus, query.getStatus());
            }
        }
        lqw.orderByAsc(AiTransferRules::getRank);
        return lqw;
    }


    @Override
    public Long addAiTransferRules(AiTransferRulesMp3AddDTO dto) {
        if (dto == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (StrUtil.isBlank(dto.getQuestion())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }

        long l = SnowflakeIdFactory.SNOW.nextId();
        String uid = AuthorizationDataUtil.getRequestData().getUid();
        AiTransferRules aiTransferRules = new AiTransferRules();
        aiTransferRules.setRefId(uid);
        aiTransferRules.setBusinessValue(dto.getAnswer());
        aiTransferRules.setBusinessNote(dto.getQuestion());
        QuestionTextTransferMp3VO textTransferGenerateMp3 = emotivoiceService.getTextTransferGenerateMp3(dto.getQuestion(),l,dto.getAnnouncer());

        aiTransferRules.setMp3Path(textTransferGenerateMp3.getDownloadPath());
        aiTransferRules.setBusinessType(AiTransferRuleEnum.QUESTION.getRuleType());
        aiTransferRules.setMp3Duration(textTransferGenerateMp3.getMp3Duration() != null ? textTransferGenerateMp3.getMp3Duration() + "" : null);
        aiTransferRules.setId(l);
        aiTransferRules.setAnnouncer(dto.getAnnouncer());
        aiTransferRules.setStatus(dto.getStatus());
        if (dto.getMoveId() != null && dto.getMoveType() != null) {

            AiTransferRules byId = this.getById(dto.getMoveId());
            if (byId == null) {
                throw new BizException("move error!","移动失败，移动对象不存在");
            }

            Integer rank = byId.getRank();

            if (dto.getMoveType() == 1) {
                this.update(Wrappers.<AiTransferRules>lambdaUpdate()
                        .setSql("rank = rank + 1")
                        .eq(AiTransferRules::getRefId,uid)
                        .eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType())
                        .ge(AiTransferRules::getRank,rank));
            }

            if (dto.getMoveType() == 2) {
                this.update(Wrappers.<AiTransferRules>lambdaUpdate()
                                .setSql("rank = rank - 1")
                        .eq(AiTransferRules::getRefId,uid)
                        .eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType())
                        .le(AiTransferRules::getRank,rank));

            }
            aiTransferRules.setRank(rank);
        }else{
            AiTransferRules last =
                    this.getOne(Wrappers.<AiTransferRules>lambdaQuery().eq(AiTransferRules::getRefId,uid).eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType()).orderByDesc(AiTransferRules::getRank).last("limit 1"),false);
            if (last != null) {
                aiTransferRules.setRank(last.getRank() + 1);
            }else{
                aiTransferRules.setRank(1);
            }
        }
        aiTransferRules.setNote(dto.getNote());
        this.save(aiTransferRules);
        return l;
    }

    @Override
    public Boolean updateAiTransferRules(AiTransferRulesMp3UpdateDTO dto) {
        if (dto == null) {
            return false;
        }
        if (StrUtil.isBlank(dto.getQuestion())) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        if (dto.getId() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        AiTransferRules byId = this.getById(dto.getId());
        if (byId == null) {
            return false;
        }
        if ((StrUtil.isNotBlank(dto.getAnnouncer()) && !StrUtil.equals(byId.getAnnouncer(),dto.getAnnouncer())) || !StrUtil.equals(byId.getBusinessNote(),dto.getQuestion())) {
            QuestionTextTransferMp3VO textTransferGenerateMp3 = emotivoiceService.getTextTransferGenerateMp3(dto.getQuestion(),dto.getId(),dto.getAnnouncer());
            byId.setMp3Path(textTransferGenerateMp3.getDownloadPath());
            byId.setMp3Duration(textTransferGenerateMp3.getMp3Duration() != null ? textTransferGenerateMp3.getMp3Duration() + "" : null);
        }
        byId.setBusinessNote(dto.getQuestion());
        byId.setStatus(dto.getStatus());
        byId.setAnnouncer(dto.getAnnouncer());
        byId.setBusinessValue(dto.getAnswer());
        byId.setNote(dto.getNote());
        this.updateById(byId);
        return true;
    }

    @Override
    public Boolean deleteAiTransferRules(Long id) {
        return this.removeById(id);
    }

    @Override
    public PageDTO<AiTransferRulesMp3VO> getAiTransferRulesList(PageDTO query) {
        Page<AiTransferRules> page = PageUtil.query(query);
        LambdaQueryWrapper<AiTransferRules> lqw = new LambdaQueryWrapper<>();
        lqw.eq(AiTransferRules::getRefId,AuthorizationDataUtil.getRequestData().getUid());
        lqw.eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType());
        lqw.orderByAsc(AiTransferRules::getRank);
        lqw.eq(AiTransferRules::getStatus,AiTransferStatusEnum.SELECTED.getStatus()+"");
        page = this.page(page,lqw);
        List<AiTransferRules> records = page.getRecords();
        List<AiTransferRulesMp3VO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {
            for (AiTransferRules aiTransferRule : records) {
                AiTransferRulesMp3VO aiTransferRulesMp3VO1 = new AiTransferRulesMp3VO();
                aiTransferRulesMp3VO1.setAnswer(aiTransferRule.getBusinessValue());
                aiTransferRulesMp3VO1.setQuestion(aiTransferRule.getBusinessNote());
                aiTransferRulesMp3VO1.setRank(aiTransferRule.getRank());
                aiTransferRulesMp3VO1.setId(aiTransferRule.getId());
                aiTransferRulesMp3VO1.setMp3Path(aiTransferRule.getMp3Path());
                aiTransferRulesMp3VO1.setMp3Duration(aiTransferRule.getMp3Duration());
                aiTransferRulesMp3VO1.setStatus(aiTransferRule.getStatus());
                aiTransferRulesMp3VO1.setAnnouncer(aiTransferRule.getAnnouncer());
                aiTransferRulesMp3VO1.setNote(aiTransferRule.getNote());
                list.add(aiTransferRulesMp3VO1);
            }
        }
        PageDTO<AiTransferRulesMp3VO> build = PageUtil.build(page,AiTransferRulesMp3VO.class,(source,target) -> setOther(null));
        build.setRecords(list);
        return build;
    }

    @Override
    public Boolean aiTransferRulesMove(AiTransferRulesMp3MoveDTO dto) {
        if (dto == null || dto.getId() == null || dto.getMoveType() == null) {
            throw new BizException(ResultCode.BAD_REQUEST);
        }
        Long id = dto.getId();
        AiTransferRules byId = this.getById(id);
        if (byId == null) {
            return false;
        }
        String uid = AuthorizationDataUtil.getRequestData().getUid();

        if (dto.getMoveType() == 1) {
            AiTransferRules previous = this.getOne(Wrappers.<AiTransferRules>lambdaQuery()
                    .eq(AiTransferRules::getRefId,uid)
                    .eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType())
                    .lt(AiTransferRules::getRank,byId.getRank()).
                    orderByDesc(AiTransferRules::getRank).last("limit 1"),false);

            if (previous == null) {
                return false;
            }
            Integer rank = previous.getRank();
            previous.setRank(byId.getRank());
            byId.setRank(rank);
            this.updateBatchById(ListUtil.toList(byId,previous));
            return true;
        }
        if (dto.getMoveType() == 2) {
            AiTransferRules next = this.getOne(Wrappers.<AiTransferRules>lambdaQuery()
                    .eq(AiTransferRules::getRefId,uid)
                    .eq(AiTransferRules::getBusinessType,AiTransferRuleEnum.QUESTION.getRuleType())
                    .gt(AiTransferRules::getRank,byId.getRank()).
                    orderByAsc(AiTransferRules::getRank).last("limit 1"),false);
            if (next == null) {
                return false;
            }
            Integer rank = next.getRank();
            next.setRank(byId.getRank());
            byId.setRank(rank);
            this.updateBatchById(ListUtil.toList(byId,next));
            return true;
        }
        return false;
    }
}
