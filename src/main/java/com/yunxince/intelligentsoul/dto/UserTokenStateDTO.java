package com.yunxince.intelligentsoul.dto;

import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-11
 */
@Data
public class UserTokenStateDTO {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String token;

    private Long createUserId;

    private Long updateUserId;

    private Long createTime;

    private Long updateTime;

    /**
     * 是否有效,1有效,0无效
     */
    private Integer enable;

    /**
     * 到期时间
     */
    private Long expireTime;

    private Integer tokenStatus;



}
