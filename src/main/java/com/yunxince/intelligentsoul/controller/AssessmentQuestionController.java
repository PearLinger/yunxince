package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.entity.po.AssessmentQuestionPO;
import com.yunxince.intelligentsoul.service.IAssessmentQuestionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 * 测评问题表
 *
 * @author tsq
 * @since 2025-01-04
 */
@RestController
@RequestMapping("/v1/intelligentsoul/assessment-question/")
public class AssessmentQuestionController {


    @Resource
    private IAssessmentQuestionService assessmentQuestionService;

    /**
     * 新建测评问题
     *
     * @param assessmentUserId
     * @param questionTemplateId
     * @return {@link R }<{@link Integer }>
     */
    @PostMapping("/add")
    public R<Integer> add(@RequestParam Long assessmentUserId, @RequestParam Long questionTemplateId) {
        return success(assessmentQuestionService.add(assessmentUserId, questionTemplateId));
    }

    /**
     * 更新测评问题备注
     *
     * @param id   主键Id
     * @param note 备注
     * @return
     */
    @PostMapping("/note")
    public R<Integer> updateAssessmentQuestionNote(@RequestParam Long id, @RequestParam String note) {
        return success(assessmentQuestionService.updateAssessmentQuestionNote(id, note));
    }

    /**
     * 删除
     *
     * @return {@link R }<{@link Integer }>
     */
    @DeleteMapping
    public R<Integer> delete(@RequestParam Long id) {
        return success(assessmentQuestionService.delete(id));
    }

    /**
     * 复制测评问题
     *
     * @param assessmentQuestionId
     * @return {@link R }<{@link Integer }>
     */
    @PostMapping("/copy")
    public R<Integer> copy(@RequestParam Long assessmentQuestionId) {
        return success(assessmentQuestionService.copy(assessmentQuestionId));
    }

    /**
     * 保存为本地模板
     *
     * @param assessmentQuestionId
     * @return {@link R }<{@link Integer }>
     */
    @PostMapping("/save-to-template")
    public R<Integer> saveToTemplate(@RequestParam Long assessmentQuestionId) {
        return success(assessmentQuestionService.saveToTemplate(assessmentQuestionId));
    }


    /**
     * 测评问题列表
     *
     * @param assessmentUserId 问题模板id
     * @return the r
     */
    @PostMapping("list")
    public R<List<AssessmentQuestionPO>> listAssessmentQuestion(@RequestParam Long assessmentUserId) {
        return success(assessmentQuestionService.listAssessmentQuestion(assessmentUserId));
    }


}
