package com.yunxince.intelligentsoul.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2025-01-12
 */
@Data
public class Metadata extends Model<Metadata> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String uid;

    /**
     * 元数据类型
     */
    private String type;

    /**
     * 元数据值
     */
    private String data;

    /**
     * client/server
     */
    private String dataSource;

    @TableField(fill = FieldFill.INSERT)
    private Long createTime;


}
