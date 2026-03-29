package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import com.yunxince.intelligentsoul.entity.AssessmentFile;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 问题模板表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@TableName("question_template")
@Data
public class QuestionTemplatePO extends BaseModel<AssessmentFile> {

    private static final long serialVersionUID = 1L;

    /**
     * 模板编码
     */
    private String name;

    /**
     * 模板备注
     */
    private String note;

    /**
     * 问题数目
     */
    private Integer num;

    /**
     * 0 系统内置 1用户添加 2拷贝数据
     */
    private Integer type;


    /**
     * 排序
     */
    private Integer sort;


    private String code;

    /**
     * 播音员
     */
    private String announcer;
}