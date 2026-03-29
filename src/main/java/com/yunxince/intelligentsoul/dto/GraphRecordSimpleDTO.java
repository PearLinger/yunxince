package com.yunxince.intelligentsoul.dto;


import lombok.Data;

@Data
public class GraphRecordSimpleDTO {

    /**
     * 评测主键id
     */
    private Long assessmentGraphRecordId;

    /**
     * 评测模板id(从问题模板拷贝过来)
     */
    private Long questionTemplateId;

}
