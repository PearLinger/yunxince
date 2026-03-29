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
@TableName("config")
public class ConfigPO extends BaseModel<ConfigPO> {

    private static final long serialVersionUID = 1L;


    /**
     * 上位机UID
     */
    private String configKey;

    /**
     * 上位机名称
     */
    private String configValue;


    /**
     * 备注
     */
    private String note;
}
