package com.yunxince.intelligentsoul.vo;

import lombok.Data;

/**
 * <p>
 *
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
@Data
public class AssessmentUserDataVO {

    private static final long serialVersionUID = 1L;
    ///**
    // * 序号
    // */
    //private Long id;
    /**
     * 被评估人姓名
     */
    private String name;


    /**
     * 问题数量
     */
    private Integer questionCount;

    /**
     * 图表数量
     */
    private Integer graphCount;

    /**
     * 视频数量
     */
    private Integer videoCount;
    /**
     * 报告数量
     */
    private Integer reportCount;





}
