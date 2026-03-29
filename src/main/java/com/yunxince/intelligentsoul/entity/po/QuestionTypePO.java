package com.yunxince.intelligentsoul.entity.po;


import lombok.Data;

@Data
public class QuestionTypePO {

    /**
     * 题目类别名称
     */
    private String name;

    /**
     * 题目表示
     */
    private String code;

    /**
     * 颜色
     */
    private String color;

    /**
     * 备注
     */
    private String note;
}
