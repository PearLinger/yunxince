package com.yunxince.intelligentsoul.entity.dto;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AddAssessmentUserDTO {
    @NotNull(message = "dataTreeId不能为空")
    private Long dataTreeId;

    /**
     * 评测人姓名
     */
    @NotBlank(message = "被测人姓名不能为空")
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

    /**
     * 备注
     */
    private String note;

    /**
     * 主键id
     */
    private Long id;
}
