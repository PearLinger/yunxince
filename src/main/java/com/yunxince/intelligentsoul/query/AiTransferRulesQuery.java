package com.yunxince.intelligentsoul.query;

import lombok.Data;
import java.util.Date;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-04-03
*/
@Data
public class AiTransferRulesQuery {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 业务类型
    */
    private String businessType;

    /**
    * 业务值
    */
    private String businessValue;

    /**
    * 关联id
    */
    private String refId;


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
    * 业务信息
    */
    private String businessNote;


    /**
     * 父id
     */
    private Long parentId;

    /**
     * 子id
     */
    private Long sonId;



    /**
     * 排序字段
     */
    private Integer rank;

    private String mp3Path;

    private String mp3Duration;

    private String status;

}
