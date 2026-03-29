package com.yunxince.intelligentsoul.entity.dto;


import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.QuestionArrangePO;
import lombok.Data;

@Data
public class QuestionArrangeDTO {


    /**
     * 新增为0
     */
    private Long id;

    /**
     * 问题编码，逗号分割
     */
    private String questionCodes;

    /**
     * 是否选中
     */
    private Integer selected;


    /**
     * 排序
     */
    private Integer sort;


    public static QuestionArrangeDTO toDTO(QuestionArrangePO questionArrangePO) {
        QuestionArrangeDTO questionArrangeDTO = new QuestionArrangeDTO();
        questionArrangeDTO.setId(questionArrangePO.getId());
        questionArrangeDTO.setQuestionCodes(questionArrangePO.getQuestionCodes());
        questionArrangeDTO.setSelected(questionArrangePO.getSelected());
        questionArrangeDTO.setSort(questionArrangePO.getSort());
        return questionArrangeDTO;
    }

    public static QuestionArrangePO toPO(Long questionTemplateId, QuestionArrangeDTO questionArrangeDTO) {
        QuestionArrangePO questionArrangePO = new QuestionArrangePO();
        questionArrangePO.setId(SnowflakeIdFactory.SNOW.nextId());
        questionArrangePO.setQuestionCodes(questionArrangeDTO.getQuestionCodes());
        questionArrangePO.setQuestionTemplateId(questionTemplateId);
        questionArrangePO.setSelected(questionArrangeDTO.getSelected());
        questionArrangePO.setSort(questionArrangeDTO.getSort());
        return questionArrangePO;
    }

}
