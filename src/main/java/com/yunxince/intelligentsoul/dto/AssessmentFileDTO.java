package com.yunxince.intelligentsoul.dto;

import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-03-01
 */
@Data
public class AssessmentFileDTO {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 文件地址
     */
    private String filePath;

    /**
     * 备注
     */
    private String note;

    /**
     * 业务id
     */
    private Long businessId;

    /**
     * 默认取文件名
     */
    private String name;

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
     * 大小M
     */
    private String size;

    /**
     * 业务类型
     */
    private String type;


}
