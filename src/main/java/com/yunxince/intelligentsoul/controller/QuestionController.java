package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.TemplateProblemCopyDTO;
import com.yunxince.intelligentsoul.service.IAssessmentQuestionService;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;
import com.yunxince.intelligentsoul.dto.QuestionVoiceDTO;
import com.yunxince.intelligentsoul.entity.dto.*;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import com.yunxince.intelligentsoul.entity.po.QuestionTypePO;
import com.yunxince.intelligentsoul.service.IQuestionTemplateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static com.yunxince.intelligentsoul.common.R.success;
import static com.yunxince.intelligentsoul.constants.QuestionConstant.USER_CUSTOM_QUESTION_TEMPLATE;

/**
 * 问题表
 *
 * @author tsq
 * @since 2025-01-04
 */
@RestController
@RequestMapping("/v1/intelligentsoul/question")
public class QuestionController {


    @Resource
    private IQuestionTemplateService questionTemplateService;

    @Resource
    private IAssessmentQuestionService iAssessmentQuestionService;



    /**
     * 问题类型列表
     *
     * @return {@link R}<{@link List}<{@link QuestionTemplatePO}>>
     */
    @GetMapping("type/list")
    public R<List<QuestionTypePO>> listQuestionType() {
        return success(questionTemplateService.listQuestionType());
    }


    /**
     * 题库模板列表
     *
     * @return {@link R}<{@link List}<{@link QuestionTemplatePO}>>
     */
    @GetMapping("template/list")
    public R<List<QuestionTemplatePO>> listQuestionTemplate() {
        return success(questionTemplateService.listQuestionTemplate());
    }

    /**
     * 更新题库模板基本信息,调整顺序,名称,备注
     *
     * @param questionTemplate
     * @return {@link R}<{@link Integer}>
     */
    @PostMapping("template")
    public R<Integer> updateQuestionTemplate(@RequestBody QuestionTemplateDTO questionTemplate) {
        return success(questionTemplateService.updateQuestionTemplate(questionTemplate));
    }

    /**
     * 删除题库模板
     *
     * @param questionTemplateId
     * @return {@link R}<{@link Integer}>
     */
    @DeleteMapping("template")
    public R<Integer> deleteQuestionTemplate(@RequestParam Long questionTemplateId) {
        return success(questionTemplateService.deleteQuestionTemplate(questionTemplateId));
    }


    /**
     * 更新模板问题
     *
     * @param questionTemplateContentDTO
     * @return {@link R}<{@link Integer}>
     */
    @PostMapping("/template/update-question")
    public R<Integer> updateQuestionTemplateQuestion(@RequestBody @Validated QuestionTemplateContentDTO questionTemplateContentDTO) {
        return success(questionTemplateService.updateQuestionTemplateContent(QuestionTemplateContentDTO.toQuestionTemplateDetailDTO(questionTemplateContentDTO)));
    }


    /**
     * 更新模板内容
     *
     * @param questionTemplateDetailDTO
     * @return {@link R}<{@link Integer}>
     */
    @PostMapping("/template/update-content")
    public R<Integer> updateQuestionTemplateContent(@RequestBody @Validated QuestionTemplateDetailDTO questionTemplateDetailDTO) {
        return success(questionTemplateService.updateQuestionTemplateContent(questionTemplateDetailDTO));
    }

    /**
     * 获取模板内容
     *
     * @param questionTemplateId
     * @return {@link R }<{@link Integer }>
     */
    @GetMapping("template")
    public R<QuestionTemplateDetailDTO> getQuestionTemplateDetail(@RequestParam Long questionTemplateId) {
        return success(questionTemplateService.getQuestionTemplateDetail(questionTemplateId));
    }


    /**
     * 获取模板内容
     *
     * @param questionTemplateId
     * @return {@link R }<{@link Integer }>
     */
    @GetMapping("template/v2")
    public R<List<List<QuestionAndArrangeDTO>>> listQuestionTemplateDetail(@RequestParam Long questionTemplateId) {
        return success(questionTemplateService.listQuestionTemplateDetail(questionTemplateId));
    }

    /**
     * 复制模板(新建问题时会引用系统模板,系统模板变化不影响新建的问题,测试的问题也会收到新建问题的变化二变化)
     *
     * @param questionTemplateId 需要复制的模板id
     * @return {@link R }<{@link Integer }>
     */
    @PostMapping("template/copy")
    public R<Long> copyTemplate(@RequestParam Long questionTemplateId) {
        return success(questionTemplateService.copyTemplate(questionTemplateId,USER_CUSTOM_QUESTION_TEMPLATE));
    }

    /**
     * api/v1/intelligentsoul/question/template/update-question 更新问题完毕之后传递主键id获取mp3文件
     * @param dto
     * @return
     */
    @PostMapping("/template/question/getVoice")
    public R<QuestionTextTransferMp3VO> getVoice(@RequestBody @Validated QuestionVoiceDTO dto) {
        return success(questionTemplateService.getVoice(dto));
    }


    /**
     * 复制题集到人员
     */
    @PostMapping("/template/copyToUser")
    public R<Boolean> copyTemplateToUser(@RequestBody TemplateProblemCopyDTO dto) {
        try {
            iAssessmentQuestionService.copyAssessmentQuestion(dto.getCopyAssessmentUserId(),dto.getAssessmentQuestionId(),
                    dto.getPeopleDTOs().stream().map(TemplateProblemCopyDTO.PeopleDTO::getAssessmentUserId).collect(Collectors.toList()));
            return success(true);
        } catch (Exception e) {
            throw new BizException("复制失败", "复制失败");
        }
    }
}
