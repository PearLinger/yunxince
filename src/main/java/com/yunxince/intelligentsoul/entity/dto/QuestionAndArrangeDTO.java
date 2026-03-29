package com.yunxince.intelligentsoul.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class QuestionAndArrangeDTO extends QuestionDTO{

    private Long questionArrangeId;

    public static QuestionAndArrangeDTO toDTO(QuestionDTO questionPO, Long questionArrangeId) {
        QuestionAndArrangeDTO questionAndArrangeDTO = new QuestionAndArrangeDTO();
        questionAndArrangeDTO.setId(questionPO.getId());
        questionAndArrangeDTO.setQuestionArrangeId(questionArrangeId);
        questionAndArrangeDTO.setQuestion(questionPO.getQuestion());
        questionAndArrangeDTO.setAnswer(questionPO.getAnswer());
        questionAndArrangeDTO.setAnswerType(questionPO.getAnswerType());
        questionAndArrangeDTO.setCode(questionPO.getCode());
        questionAndArrangeDTO.setColor(questionPO.getColor());
        questionAndArrangeDTO.setInterval(questionPO.getInterval());
        questionAndArrangeDTO.setNote(questionPO.getNote());
        questionAndArrangeDTO.setScoreBlock(questionPO.getScoreBlock());
        questionAndArrangeDTO.setSort(questionPO.getSort());
        questionAndArrangeDTO.setTime(questionPO.getTime());
        questionAndArrangeDTO.setType(questionPO.getType());
        return questionAndArrangeDTO;
    }

}
