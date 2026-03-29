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
 * @since 2025-01-14
 */
@Data
@TableName("upper_computer_register")
public class UpperComputerRegister extends Model<UpperComputerRegister> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 注册机器uid
     */
    private String uid;

    /**
     * 是否在线
     */
    private Boolean online;

    /**
     * 注册机器名称
     */
    private String name;

    /**
     * 注册机器ip
     */
    private String ip;

    /**
     * 是否同意注册并接受数据
     */
    private Boolean agree;

    /**
     * 同意后生成token，携带正确token才处理接受数据
     */
    private String token;

    @TableField(fill = FieldFill.UPDATE)
    private Long updateTime;

    /**
     * 创建的用户id
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createUserId;

    /**
     * token过期时间
     */
    private Long tokenExpireTime;

    /**
     * server/client
     */
    private String sourceData;

    /**
     * 单位为毫秒	单位为毫秒最少2000
     */
    private Integer expireCycleTime;


}
