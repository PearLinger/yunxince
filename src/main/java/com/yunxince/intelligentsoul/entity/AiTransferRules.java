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
 * @since 2025-04-03
 */
@Data
@TableName("ai_transfer_rules")
public class AiTransferRules extends Model<AiTransferRules> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务值
     */
    private String businessValue;


    /**
     * 关联id
     */
    private String refId;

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
     * 业务信息
     */
    private String businessNote;

    /**
     * 父id
     */
    private Long parentId;

    /**
     * 子id
     */
    private Long sonId;



    /**
     * 排序字段
     */
    private Integer rank;

    /**
     * mp3路径
     */
    private String mp3Path;

    /**
     * mp3时长
     **/
    private String mp3Duration;

    private String status;

    /**
     * 播音员
     */
    private String announcer;

    /**
     * 备注
     */
    private String note;
}
