package com.yunxince.intelligentsoul.entity.dto;


import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import lombok.Data;

import java.util.List;
import java.util.Optional;

@Data
public class QuestionTemplateDTO {

    private Long id;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 模板备注
     */
    private String note;

    /**
     * 排序
     */
    private List<QuestionTemplateOrderDTO> sort;

    public static QuestionTemplatePO copyQuestionTemplate(QuestionTemplatePO questionTemplatePO, Integer type, QuestionTemplatePO maxSort) {
        QuestionTemplatePO newQuestionTemplatePO = new QuestionTemplatePO();
        newQuestionTemplatePO.setId(SnowflakeIdFactory.SNOW.nextId());
        newQuestionTemplatePO.setName(questionTemplatePO.getName());
        newQuestionTemplatePO.setNote(questionTemplatePO.getNote());
        newQuestionTemplatePO.setSort(Optional.ofNullable(maxSort).map(e->e.getSort()+1).orElse(1));
        newQuestionTemplatePO.setType(type);
        newQuestionTemplatePO.setNum(questionTemplatePO.getNum());
        newQuestionTemplatePO.setCode(questionTemplatePO.getCode());
        return newQuestionTemplatePO;
    }


    @Data
    public static class QuestionTemplateOrderDTO {

        private Long id;

        private Integer sort;

    }

}
