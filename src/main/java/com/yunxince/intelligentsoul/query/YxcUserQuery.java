package com.yunxince.intelligentsoul.query;

import lombok.Data;
import java.util.Date;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-01-21
*/
@Data
public class YxcUserQuery {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 用户名
    */
    private String username;

    /**
    * 密码
    */
    private String password;

    /**
    * 备注
    */
    private String note;

    /**
    * 创建时间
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
    * 电话
    */
    private String phone;

    private String uid;

    /**
    * 密码加盐值
    */
    private String salt;

    /**
    * 昵称
    */
    private String nickName;

    /**
    * 头像
    */
    private String avatar;

    /**
    * 用户状态(1启用,0停用)
    */
    private Integer state;

    /**
    * 1可编辑 2可删除 3可删除可编辑 
    */
    private Integer auth;

    private Boolean roleInitUserQuery = false;


}
