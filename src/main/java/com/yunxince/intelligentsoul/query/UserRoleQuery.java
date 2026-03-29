package com.yunxince.intelligentsoul.query;

import lombok.Data;
import java.util.Date;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-01-13
*/
@Data
public class UserRoleQuery {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 用户id
    */
    private Long userId;

    /**
    * 角色id
    */
    private Long roleId;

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
    * 1可编辑 2可删除 3可删除可编辑 
    */
    private Integer auth;


}
