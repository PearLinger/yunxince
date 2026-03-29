package com.yunxince.intelligentsoul.dto;

import lombok.Data;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-12
 */
@Data
public class MetadataDTO {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String uid;

    /**
     * 元数据类型
     */
    private String type;

    /**
     * 元数据值
     */
    private String data;

    /**
     * client/server
     */
    private String dataSource;

    private Long createTime;


}
