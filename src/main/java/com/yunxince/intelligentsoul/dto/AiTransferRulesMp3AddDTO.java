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
public class AiTransferRulesMp3AddDTO {

    private static final long serialVersionUID = 1L;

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
     * 被移动主键id
     */
    private Long moveId;

    /**
     * 1在上方加入一行,2在下方加入一行
     */
    private Integer moveType;

    /**
     * 播音员id
     */
    private String announcer;


    /**
     * 备注
     */
    private String note;


}
