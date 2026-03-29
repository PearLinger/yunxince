package com.yunxince.intelligentsoul.vo;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AssessmentUserRetVO {
    private Long id;

    private Long dataTreeId;

    /**
     * 评测人姓名
     */
    private String name;


    /**
     * 别名
     */
    private String alias;

    /**
     * 性别，0男1女
     */
    private Integer sex;

    /**
     * 籍贯
     */
    private String nativePlace;

    /**
     * 证件类型0身份证
     */
    private Integer certType;

    /**
     * 证件号码
     */
    private String certCode;


    /**
     * 头像
     */
    private String avatar;

    /**
     * 出国情况
     */
    private String goAbroad;

    /**
     * 首席评估用户名
     */
    private String chiefAssessmentName;

    private String note;


}
