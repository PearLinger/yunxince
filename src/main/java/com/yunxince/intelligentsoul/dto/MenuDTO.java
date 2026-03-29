package com.yunxince.intelligentsoul.dto;

import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-22
 */
@Data
public class MenuDTO {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单编码
     */
    private String code;

    /**
     * 上级菜单id
     */
    private Long parentId;

    /**
     * 路径/
     */
    private String path;

    /**
     * 图标
     */
    private String icon;

    /**
     * 类型:0菜单，1按钮
     */
    private String type;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建事件
     */
    private Long createTime;

    /**
     * 更新时间
     */
    private Long updateTime;

    /**
     * 创建用户id
     */
    private Long createUserId;

    /**
     * 更新用户id
     */
    private Long updateUserId;

    /**
     * 级别(一级菜单)
     */
    private Integer level;


}
