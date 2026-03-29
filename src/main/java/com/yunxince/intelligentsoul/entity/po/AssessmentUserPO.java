package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 评测用户表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("assessment_user")
public class AssessmentUserPO extends BaseModel<AssessmentUserPO> {

    private static final long serialVersionUID = 1L;


    /**
     * 评测人姓名
     */
    private String name;

    /**
     * 备注信息
     */
    private String note;

    /**
     * 编码
     */
    private String code;

    /**
     * 别名
     */
    private String alias;

    /**
     * 性别，0男1女
     */
    private Integer sex;

    /**
     * 籍贯
     */
    private String nativePlace;

    /**
     * 证件类型0身份证
     */
    private Integer certType;

    /**
     * 证件号码
     */
    private String certCode;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 身高
     */
    private Integer height;

    /**
     * 体重
     */
    private Integer weight;

    /**
     * 身体状况0好
     */
    private Integer physicalCondition;

    /**
     * 状况描述：饥饿，寒冷，疼痛，服药，吸毒
     */
    private Integer conditionDesc;

    /**
     * 公司
     */
    private String company;

    /**
     * 职位
     */
    private String job;

    /**
     * 居住地址
     */
    private String address;

    /**
     * 出国情况
     */
    private String goAbroad;

    /**
     * 首席评估用户名
     */
    private String chiefAssessmentName;

    /**
     * 首席评估职位
     */
    private String chiefAssessmentJob;

    /**
     * 首席评估资质
     */
    private String chiefAssessmentQualification;

    /**
     * 首席评估资质编码
     */
    private String chiefAssessmentQualificationCode;

    /**
     * 首席评估机构
     */
    private String chiefAssessmentInstitution;

    /**
     * 复核用户名
     */
    private String reCheckName;

    /**
     * 复核职位
     */
    private String reCheckJob;

    /**
     * 复核资质
     */
    private String reCheckQualification;

    /**
     * 复核资质编码
     */
    private String reCheckQualificationCode;

    /**
     * 复核机构
     */
    private String reCheckInstitution;

    /**
     * 评估地址
     */
    private String assessmentAddress;

    /**
     * 评估环境
     */
    private String assessmentEnvironment;

    /**
     * 评估时间
     */
    private Integer assessmentTime;

    /**
     * 评估结果
     */
    private String assessmentResult;

    /**
     * 图形特征
     */
    private String graphFeature;

    /**
     * 评估情况
     */
    private String assessmentCondition;


    /**
     * 民族
     */
    private String nation;


    /**
     * 树节点id
     */
    private Long dataTreeId;

    private String salary;


    /**
     * 0没有删除，删除后用主键占位
     */
    private Long deleted;
}