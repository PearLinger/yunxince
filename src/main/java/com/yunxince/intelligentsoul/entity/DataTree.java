package com.yunxince.intelligentsoul.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-02-23
 */
@Data
@TableName("data_tree")
public class DataTree extends Model<DataTree> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 编码
     */
    private String code;

    /**
     * 备注
     */
    private String note;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private Long updateTime;

    /**
     * 创建用户id
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createUserId;

    /**
     * 更新用户id
     */
    @TableField(fill = FieldFill.UPDATE)
    private Long updateUserId;

    /**
     * uid
     */
    @TableField(fill = FieldFill.INSERT)
    private String uid;

    /**
     * 父级id,默认为0
     */
    private Long parentId;

    /**
     * 数据树类型
     */
    private String type;

    /**
     * 级别
     */
    private Integer level;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 路径
     */
    private String path;

    /**
     * 路径名称
     */
    private String pathName;

    /**
     * 原始id（初始和id一致）
     */
    private Integer oldId;

    /**
     * 原始uid（初始和uid一致）
     */
    private Integer oldUid;

    /**
     * IMPORT, CREATE, SYNC分别表示导入，本机创建，同步
     */
    private String source;

    /**
     * 排序字段
     */
    private Integer treeSort;

    /**
     * 0没有删除，删除后用主键占位
     */
    private Long deleted;


}
