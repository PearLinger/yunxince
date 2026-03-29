package com.yunxince.intelligentsoul.query;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-01-13
*/
@Data
public class RoleQuery {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 角色名称
    */
    private String roleName;

    /**
    * 角色编码
    */
    private String roleCode;

    /**
    * 备注
    */
    private String note;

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
    * uid
    */
    private String uid;

    /**
    * 1可编辑 2可删除 3可删除可编辑 
    */
    private Integer auth;

    private List<Long> ids;


}
