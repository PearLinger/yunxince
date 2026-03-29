package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 采集数据表
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Data
@TableName("assessment_graph_data")
public class AssessmentGraphDataPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;


    /**
     * data数据相对存储路径
     */
    private String data;


    private Integer type;

    /**
     * 所属图表记录id
     */
    private Long assessmentGraphRecordId;


    private Long updateTime;
}
