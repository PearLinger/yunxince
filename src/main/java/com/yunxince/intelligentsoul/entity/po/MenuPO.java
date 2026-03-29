package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("menu")
public class MenuPO extends BaseModel<MenuPO> {

    private static final long serialVersionUID = 1L;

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
    private Integer order;
}