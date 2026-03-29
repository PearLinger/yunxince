package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-04-03
 */
@Data
public class AiTransferRulesMp3UpdateDTO {

    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @NotNull
    private Long id;

    /**
     * 问题
     */
    @NotBlank
    private String question;

    /**
     * 答案
     */
    private String answer;

    /**
     * 使用状态(1:启用 0:停用)
     */
    @NotBlank
    private String status;

    /**
     * 播音员id
     */
    private String announcer;

    /**
     * 备注
     */
    private String note;


}
