package com.yunxince.intelligentsoul.dto;

import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-26
 */
@Data
public class AssessmentVideoDTO {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 视频地址
     */
    private String video;

    /**
     * 备注
     */
    private String note;

    /**
     * 所属评测人id
     */
    private Long assessmentUserId;

    /**
     * 默认取文件名
     */
    private String name;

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
     * 大小(M)
     */
    private Integer size;


}
