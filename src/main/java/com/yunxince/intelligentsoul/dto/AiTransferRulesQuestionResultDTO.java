package com.yunxince.intelligentsoul.dto;

import lombok.Data;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 18:27
 */
@Data
public class AiTransferRulesQuestionResultDTO {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 问题
     */
    private String question;


    /**
     * 排序字段
     */
    private Integer rank;

    /**
     * 答案
     */
    private String answer;

    /**
     * MP3转答案内容
     */
    private String mp3Answer;

    /**
     * 答案状态（true答案正确 false答案错误）
     */
    private Boolean answerStatus;


    private String answerMp3Path;


    /**
     * 音频路径
     */
    private String mp3Path;


    /**
     * 音频时长
     */
    private String mp3Duration;

}
