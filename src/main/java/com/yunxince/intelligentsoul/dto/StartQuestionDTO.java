package com.yunxince.intelligentsoul.dto;


import lombok.Data;

@Data
public class StartQuestionDTO {

    /**
     * 开始时间
     */
    private Long startTime;

    /**
     * 用作结束的id
     */
    private Long questionAnswerRecordId;

}
