package com.yunxince.intelligentsoul.entity.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class QuestionTemplateContentDTO {

    @NotNull
    private Long questionTemplateId;



    @NotEmpty
    private List<QuestionDTO> questionDTOList;


    public static QuestionTemplateDetailDTO toQuestionTemplateDetailDTO(QuestionTemplateContentDTO questionTemplateContentDTO) {
        QuestionTemplateDetailDTO questionTemplateDetailDTO = new QuestionTemplateDetailDTO();
        questionTemplateDetailDTO.setQuestionTemplateId(questionTemplateContentDTO.getQuestionTemplateId());
        questionTemplateDetailDTO.setQuestionDTOList(questionTemplateContentDTO.getQuestionDTOList());
        // 为null表示不更新此项
        questionTemplateDetailDTO.setQuestionArrangeDTOList(questionTemplateDetailDTO.getQuestionArrangeDTOList());
        return questionTemplateDetailDTO;
    }
}
