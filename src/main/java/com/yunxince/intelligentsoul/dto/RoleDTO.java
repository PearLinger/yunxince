package com.yunxince.intelligentsoul.dto;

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
public class RoleDTO {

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
     * uid
     */
    private String uid;

    /**
     * 1可编辑 2可删除 3可删除可编辑 
     */
    private Integer auth;


}
