package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-02-12
 */
@Data
public class DataTreeAddUserDTO {

    private static final long serialVersionUID = 1L;
    private Long id;

    /**
     * 名称
     */
    @NotBlank(message = "名称不能为空")
    private String name;

    ///**
    // * 编码
    // */
    //private String code;
    //
    ///**
    // * 备注
    // */
    //private String note;

    ///**
    // * 创建时间
    // */
    //private Long createTime;
    //
    ///**
    // * 更新时间
    // */
    //private Long updateTime;
    //
    ///**
    // * 创建用户id
    // */
    //private Long createUserId;
    //
    ///**
    // * 更新用户id
    // */
    //private Long updateUserId;


    /**
     * 父级id,默认为0
     */
    @NotNull(message = "父级id不能为空")
    private Long parentId = 0L;

    /**
     * 数据类型,供前端根据不同类型做业务处理(如新增项目,新增人员信息等等)
     */
    private String dataTreeType;

    private String dataType;

    /**
     * 备注
     */
    private String note;




}
