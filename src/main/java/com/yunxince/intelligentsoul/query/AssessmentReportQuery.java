package com.yunxince.intelligentsoul.query;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

/**
* <p>
* 报告
* </p>
*
* @author yangyi
* @since 2025-01-26
*/
@Data
@Builder
public class AssessmentReportQuery {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
    * 备注
    */
    private String note;

    /**
    * 报告地址
    */
    private String report;

    /**
    * 所属测评人
    */
    private Long assessmentUserId;

    /**
    * 报告名称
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
    * 报告内容配置
    */
    private String reportContentConfig;


}
