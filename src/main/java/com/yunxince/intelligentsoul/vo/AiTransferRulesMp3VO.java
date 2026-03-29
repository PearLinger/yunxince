package com.yunxince.intelligentsoul.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-04-03
 */
@Data
public class AiTransferRulesMp3VO {

    private static final long serialVersionUID = 1L;

    /**
     * 问题
     */
    private String question;

    /**
     * 答案
     */
    private String answer;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 音频路径
     */
    private String mp3Path;

    /**
     * 音频时长
     */
    private String mp3Duration;

    /**
     * 排序
     */
    private int rank;

    /**
     * 使用状态(1:启用 0:停用)
     */
    private String status;

    /**
     * 播音员
     */
    private String announcer;

    /**
     * 备注
     */
    private String note;

}
