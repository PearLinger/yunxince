package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * <p>
 * 问题编排表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("question_arrange")
public class QuestionArrangePO extends BaseModel<QuestionArrangePO> {

    private static final long serialVersionUID = 1L;

    /**
     * 问题编码多个，分割
     */
    private String questionCodes;

    /**
     * 所属模板id展示根据id升序排列,最小的为第一遍一次内推
     */
    private Long questionTemplateId;


    /**
     * 是否选中
     */
    private Integer selected;


    /**
     * 排序
     */
    private Integer sort;

}
