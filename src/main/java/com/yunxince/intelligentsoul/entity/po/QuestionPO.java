package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 问题表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("question")
public class QuestionPO extends BaseModel<QuestionPO> {

    private static final long serialVersionUID = 1L;

    /**
     * 问题编码
     */
    private String code;

    /**
     * 问题类型
     */
    private String type;

    /**
     * 答案
     */
    private String answer;

    /**
     * 答案类型0否1是
     */
    private Integer answerType;

    /**
     * 问题内容
     */
    private String question;

    /**
     * 时间
     */
    private Integer time;

    /**
     * 间隔
     */
    private Integer interval;

    /**
     * 问题备注
     */
    private String note;

    /**
     * 所属模板id
     */
    private Long questionTemplateId;

    /**
     * 排序
     */
    private Integer sort;


    /**
     * 颜色
     */
    private String color;


    /**
     * 评分区块
     */
    private Integer scoreBlock;

    /**
     * 语音地址
     */

    private String voicePath;


    /**
     * mp3时长
     **/
    private String mp3Duration;
}