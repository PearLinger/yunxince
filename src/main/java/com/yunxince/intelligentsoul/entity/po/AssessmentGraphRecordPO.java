package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yunxince.intelligentsoul.common.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * <p>
 * 测评图谱表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("assessment_graph_record")
public class AssessmentGraphRecordPO extends BaseModel<AssessmentGraphRecordPO> {

    private static final long serialVersionUID = 1L;


    /**
     * 图谱名称
     */
    private String name;

    /**
     * 评测时长
     */
    private Integer time;

    /**
     * 开始测评时间s
     */
    private Long assessmentStartTime;

    /**
     * 结束测评时间s
     */
    private Long assessmentEndTime;

    /**
     * 配套视频地址
     */
    private String video;

    /**
     * 判定结果
     */
    private String result;

    /**
     * 备注
     */
    private String note;

    /**
     * 所属评测题id，可能为0，因为可以不基于问题建立对话
     */
    private Long assessmentQuestionId;

    /**
     * 关联题库模板id(不能直接用assessmentQuestionId关联的题库模板因为可能被修改,但图表测试的模板是固定不能变了的)
     */
    private Long questionTemplateId;

    /**
     * 所属评测用户id
     */
    private Long assessmentUserId;

    /**
     * 0 人工
     * 1 ai
     */
    private Integer type;


}
