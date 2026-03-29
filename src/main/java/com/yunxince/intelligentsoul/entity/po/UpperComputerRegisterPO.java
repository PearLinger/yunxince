package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Data
@TableName("upper_computer_register")
public class UpperComputerRegisterPO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    /**
     * 更新时间
     */
    private Long updateTime;

}