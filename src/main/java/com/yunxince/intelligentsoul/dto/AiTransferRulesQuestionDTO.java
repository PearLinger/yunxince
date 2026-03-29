package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 14:43
 */
@Data
public class AiTransferRulesQuestionDTO {
    /**
     * 主键id
     */
    @NotNull
    private Long id;
    /**
     * 答案mp3路径
     */
    private String answerMp3Path;

    /**
     * 业务id
     */
    @NotBlank(message = "问题模版id不能为空")
    private String questionTemplateId;
}
