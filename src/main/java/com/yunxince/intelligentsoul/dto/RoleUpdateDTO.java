package com.yunxince.intelligentsoul.dto;

import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-13
 */
@Data
public class RoleUpdateDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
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


}
