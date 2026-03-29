package com.yunxince.intelligentsoul.query;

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
public class UpperComputerRegisterQuery {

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

    private Long updateTime;

    /**
    * 创建的用户id
    */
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
