package com.yunxince.intelligentsoul.entity.dto;


import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;
import lombok.Data;

@Data
public class QuestionDTO {


    /**
     * 新增为0
     */
    private Long id;

    /**
     * 问题编码
     */
    private String code;

    /**
     * 问题类型
     */
    private String type;

    /**
     * 答案
     */
    private String answer;

    /**
     * 答案类型0否1是
     */
    private Integer answerType;

    /**
     * 问题内容
     */
    private String question;

    /**
     * 时间
     */
    private Integer time;

    /**
     * 间隔
     */
    private Integer interval;

    /**
     * 问题备注
     */
    private String note;

    /**
     * 排序
     */
    private Integer sort;


    /**
     * 颜色
     */
    private String color;


    /**
     * 评分区块
     */
    private Integer scoreBlock;

    /**
     * 语音地址
     */
    private String voicePath;

    /**
     * mp3时长
     **/
    private String mp3Duration;

    public static QuestionDTO toDTO(QuestionPO questionPO) {
        QuestionDTO questionDTO = new QuestionDTO();
        questionDTO.setId(questionPO.getId());
        questionDTO.setCode(questionPO.getCode());
        questionDTO.setType(questionPO.getType());
        questionDTO.setAnswer(questionPO.getAnswer());
        questionDTO.setAnswerType(questionPO.getAnswerType());
        questionDTO.setQuestion(questionPO.getQuestion());
        questionDTO.setTime(questionPO.getTime());
        questionDTO.setInterval(questionPO.getInterval());
        questionDTO.setNote(questionPO.getNote());
        questionDTO.setSort(questionPO.getSort());
        questionDTO.setColor(questionPO.getColor());
        questionDTO.setScoreBlock(questionPO.getScoreBlock());
        questionDTO.setVoicePath(questionPO.getVoicePath());
        questionDTO.setMp3Duration(questionPO.getMp3Duration());
        return questionDTO;
    }


    public static QuestionPO toPO(Long questionTemplateId, QuestionDTO questionDTO) {
        QuestionPO questionPO = new QuestionPO();
        questionPO.setId(SnowflakeIdFactory.SNOW.nextId());
        questionPO.setQuestionTemplateId(questionTemplateId);
        questionPO.setCode(questionDTO.getCode());
        questionPO.setType(questionDTO.getType());
        questionPO.setAnswer(questionDTO.getAnswer());
        questionPO.setQuestion(questionDTO.getQuestion());
        questionPO.setTime(questionDTO.getTime());
        questionPO.setInterval(questionDTO.getInterval());
        questionPO.setNote(questionDTO.getNote());
        questionPO.setSort(questionDTO.getSort());
        questionPO.setColor(questionDTO.getColor());
        questionPO.setScoreBlock(questionDTO.getScoreBlock());
        questionPO.setVoicePath(questionDTO.getVoicePath());
        questionPO.setMp3Duration(questionDTO.getMp3Duration());
        return questionPO;
    }

    public static QuestionPO toUpdatePO(Long questionTemplateId, QuestionDTO questionDTO) {
        QuestionPO questionPO = new QuestionPO();
        if (questionDTO.getId() == null) {
            throw new BizException("更新问题id不能为空","更新问题id不能为空");
        }
        questionPO.setId(questionDTO.getId());
        questionPO.setQuestionTemplateId(questionTemplateId);
        questionPO.setCode(questionDTO.getCode());
        questionPO.setType(questionDTO.getType());
        questionPO.setAnswer(questionDTO.getAnswer());
        questionPO.setAnswerType(questionDTO.getAnswerType());
        questionPO.setQuestion(questionDTO.getQuestion());
        questionPO.setTime(questionDTO.getTime());
        questionPO.setInterval(questionDTO.getInterval());
        questionPO.setNote(questionDTO.getNote());
        questionPO.setSort(questionDTO.getSort());
        questionPO.setColor(questionDTO.getColor());
        questionPO.setScoreBlock(questionDTO.getScoreBlock());
        questionPO.setVoicePath(questionDTO.getVoicePath());
        questionPO.setMp3Duration(questionDTO.getMp3Duration());
        return questionPO;
    }
}
