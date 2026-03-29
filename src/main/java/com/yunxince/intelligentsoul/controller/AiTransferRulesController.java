package com.yunxince.intelligentsoul.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.dto.*;
import com.yunxince.intelligentsoul.enums.AiTransferRuleEnum;
import com.yunxince.intelligentsoul.service.AiTransferRulesService;
import com.yunxince.intelligentsoul.service.SensevoiceService;
import com.yunxince.intelligentsoul.vo.AiTransferRulesMp3VO;
import com.yunxince.intelligentsoul.vo.AnnouncerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.yunxince.intelligentsoul.vo.AiTransferRulesVO;
import com.yunxince.intelligentsoul.query.AiTransferRulesQuery;

import java.util.List;


/**
 * ai自动评测相关接口
 *
 * @author yangyi
 * @since 2025-04-03
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/ai/transfer/rules")
public class AiTransferRulesController {

    private final AiTransferRulesService aiTransferRulesService;

    private final SensevoiceService sensevoiceService;

    /**
     * 获取ai自动评测流转列表(用不到这个接口)
     *
     * @param questionTemplateId
     * @return
     */
    @GetMapping("/getAiTransferRulesDTO")
    public R<AiQuestionDTO> getAiTransferRulesDTO(@RequestParam("questionTemplateId") String questionTemplateId) {

        return R.success(aiTransferRulesService.getAiTransferRulesDTO(questionTemplateId,AiTransferRuleEnum.QUESTION.getRuleType()));

    }

    /**
     * websocket获取ai自动评测内容的测试接口(用不到这个接口)
     *
     * @param dto
     * @return
     */
    @PostMapping("/getAiTransferRulesQuestionResultDTO")
    public R<AiTransferRulesQuestionResultDTO> getAiTransferRulesQuestionResultDTO(@RequestBody AiTransferRulesQuestionDTO dto) {
        return R.success(aiTransferRulesService.getAiTransferRulesQuestionResultDTO(dto));
    }

    /**
     * 查询ai自动评测流转规则列表
     */
    @PostMapping("/getAiTransferRulesList")
    public R<PageDTO<AiTransferRulesMp3VO>> getAiTransferRulesList(@RequestBody PageDTO query) {
        return R.success(aiTransferRulesService.getAiTransferRulesList(query));
    }

    /**
     * 新增ai自动评测流转规则
     */
    @PostMapping("/addAiTransferRules")
    public R<Long> addAiTransferRules(@RequestBody @Validated  AiTransferRulesMp3AddDTO dto) {
        return R.success(aiTransferRulesService.addAiTransferRules(dto));
    }

    /**
     * 修改ai自动评测流转规则
     */
    @PostMapping("/updateAiTransferRules")
    public R<Boolean> updateAiTransferRules(@RequestBody @Validated AiTransferRulesMp3UpdateDTO dto) {
        return R.success(aiTransferRulesService.updateAiTransferRules(dto));
    }

    /**
     * 删除ai自动评测流转规则
     */
    @PostMapping("/deleteAiTransferRules")
    public R<Boolean> deleteAiTransferRules(@RequestParam("id") Long id) {
        return R.success(aiTransferRulesService.deleteAiTransferRules(id));
    }

    @PostMapping("/aiTransferRulesMove")
    public R<Boolean> aiTransferRulesMove(@RequestBody @Validated AiTransferRulesMp3MoveDTO dto)
    {
        return R.success(aiTransferRulesService.aiTransferRulesMove(dto));
    }

    /**
     * 获取MP3转文字结果
     *
     * @param path
     * @return
     */
    @PostMapping("/aiMp3TransferText")
    public R<String> aiMp3TransferText(@RequestParam("path") String path) {
        return R.success(sensevoiceService.getVoiceTransferText(path));
    }

    /**
     * 获取播音员列表
     * @return
     */
    @GetMapping("/getAnnouncer")
    public R<List<AnnouncerVO>> getAnnouncer(){
        return R.success(AnnouncerVO.announcerVOS());
    }

}
