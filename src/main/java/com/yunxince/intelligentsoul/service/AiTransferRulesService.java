package com.yunxince.intelligentsoul.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.dto.*;
import com.yunxince.intelligentsoul.entity.AiTransferRules;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yunxince.intelligentsoul.vo.AiTransferRulesMp3VO;
import com.yunxince.intelligentsoul.vo.AiTransferRulesVO;
import com.yunxince.intelligentsoul.query.AiTransferRulesQuery;
import com.yunxince.intelligentsoul.common.PageDTO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author yangyi
 * @since 2025-04-03
 */
public interface AiTransferRulesService extends IService<AiTransferRules> {

    PageDTO<AiTransferRulesVO> queryPage(PageDTO<AiTransferRulesQuery> pageDTO);

    List<AiTransferRulesVO> queryList(AiTransferRulesQuery query);

    AiTransferRulesVO getByRefId(Long refId);

    Boolean add(AiTransferRulesDTO dto);

    Boolean updateByRefId(AiTransferRulesDTO dto);

    Boolean removeByRefId(Long refId);

    AiQuestionDTO getAiTransferRulesDTO(String businessId,String businessType);

    AiTransferRulesDTO getNextAiTransferRulesDTO(AiTransferRulesQuestionDTO questionDTO);

    AiTransferRulesQuestionResultDTO getAiTransferRulesQuestionResultDTO(AiTransferRulesQuestionDTO questionDTO);

    Long addAiTransferRules(AiTransferRulesMp3AddDTO dto);

    Boolean updateAiTransferRules(AiTransferRulesMp3UpdateDTO dto);

    Boolean deleteAiTransferRules(Long id);

    PageDTO<AiTransferRulesMp3VO> getAiTransferRulesList(PageDTO query);

    Boolean aiTransferRulesMove(AiTransferRulesMp3MoveDTO dto);
}
