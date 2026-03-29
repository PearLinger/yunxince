package com.yunxince.intelligentsoul.entity.po;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/7 0:04
 *
 * CaseInfoPO类是用于映射数据库中'case_info'表的实体类（POJO，Plain Old Java Object），
 * 它继承自BaseModel，借助MyBatis Plus等相关框架方便与数据库进行交互操作，
 * 同时使用了Lombok库提供的注解来简化代码编写，自动生成Getter、Setter、equals、hashCode等方法。
 */
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("case_info")
public class CaseInfoPO extends BaseModel<CaseInfoPO> {
    /**
     * 案件编号，用于在业务层面唯一标识每个案件，对应数据库表'case_info'中的'case_no'字段。
     * 虽然此处未明确设置主键等相关数据库约束注解，但可能在BaseModel或数据库配置中有相应处理，
     * 具体取决于项目整体的数据库设计和使用的框架机制。
     */
    private String caseNo;

    /**
     * 案件名称，用于描述案件的具体名称，对应数据库表'case_info'中的'case_name'字段。
     */
    private String caseName;

    /**
     * 案发地点，记录案件发生的具体地理位置信息，对应数据库表'case_info'中的'occurrence_location'字段。
     */
    private String occurrenceLocation;

    /**
     * 立案单位，指明负责对该案件进行立案的单位名称，对应数据库表'case_info'中的'filing_unit'字段。
     */
    private String filingUnit;

    /**
     * 案发时间，用于记录案件发生的具体日期，对应数据库表'case_info'中的'occurrence_time'字段，
     * 在Java中使用java.util.Date类型来存储日期时间信息，实际应用中可能会根据业务需求进一步细化日期格式等处理。
     */
    private java.util.Date occurrenceTime;

    /**
     * 立案时间，记录案件正式立案的具体日期，对应数据库表'case_info'中的'filing_time'字段，
     * 同样使用java.util.Date类型进行存储，后续可能涉及时间的比较、格式化等操作，需结合业务场景考虑。
     */
    private java.util.Date filingTime;

    /**
     * 案件状态，用于表示案件当前所处的状态，例如“侦破中”、“已结案”等，对应数据库表'case_info'中的'case_status'字段。
     */
    private String caseStatus;

    /**
     * 测试事由，说明针对该案件进行相关测试的原因，对应数据库表'case_info'中的'test_reason'字段，
     * 通常为一段文本描述，可详细阐述测试的背景、目的等信息。
     */
    private String testReason;

    /**
     * 委托单位，指委托该案件相关业务（如测试、调查等）的单位名称，对应数据库表'case_info'中的'entrusting_unit'字段。
     */
    private String entrustingUnit;

    /**
     * 测试要求，记录针对该案件在测试等方面的具体要求，对应数据库表'case_info'中的'test_requirements'字段，
     * 以文本形式体现各项具体要求内容，便于相关人员明确操作规范。
     */
    private String testRequirements;

    /**
     * 报告抬头，一般用于显示在案件相关报告的开头部分，例如报告的标题、出具单位等信息，对应数据库表'case_info'中的'report_header'字段。
     */
    private String reportHeader;

    /**
     * 案件描述，对整个案件的详细情况进行描述，包括案件经过、涉及人员、相关证据等多方面内容，对应数据库表'case_info'中的'case_description'字段，
     * 通常是较长的文本信息，用于全面展示案件的具体情况。
     */
    private String caseDescription;
}