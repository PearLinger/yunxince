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
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_role")
public class UserRolePO extends BaseModel<UserRolePO> {

    private static final long serialVersionUID = 1L;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 角色id
     */
    private Long roleId;

}