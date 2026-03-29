package com.yunxince.intelligentsoul.dto;

import lombok.Data;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 18:25
 */
@Data
public class AiQuestionDTO {
    /**
     * 问题
     */
    private String question;

    /**
     * 业务类型
     */
    private String businessType;


    /**
     * 排序字段
     */
    private Integer rank;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 答案
     */
    private String answer;

    /**
     * mp3地址
     */
    private String mpePath;

    /**
     * 音频时长
     */
    private String mp3Duration;

}
