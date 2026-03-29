package com.yunxince.intelligentsoul.vo;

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
public class AiTransferRulesVO {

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

    /**
     * 音频路径
     */
    private String mp3Path;

    /**
     * 音频时长
     */
    private String mp3Duration;

}
