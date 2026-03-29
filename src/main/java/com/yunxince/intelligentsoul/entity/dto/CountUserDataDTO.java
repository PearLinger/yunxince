package com.yunxince.intelligentsoul.entity.dto;


import lombok.Data;

@Data
public class CountUserDataDTO {


    /**
     * 问题个数
     */
    private Integer assessmentQuestionNum;

    /**
     * 图谱个数
     */
    private Integer assessmentGraphNum;

    /**
     * 附件个数
     */
    private Integer assessmentFileNum;

    /**
     * 视频个数
     */
    private Integer assessmentVideoNum;


}
