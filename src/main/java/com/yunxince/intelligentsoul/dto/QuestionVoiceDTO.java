package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/2 19:41
 */
@Data
public class QuestionVoiceDTO {
    private Long questionId;
    @NotBlank(message = "text不能为空")
    private String text;
    /**
     * 播音员
     */
    private String announcer;

    /**
     * 所属模板id
     */
    @NotNull(message = "questionTemplateId不能为空")
    private Long questionTemplateId;
}
