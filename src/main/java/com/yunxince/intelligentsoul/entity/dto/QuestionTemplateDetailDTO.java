package com.yunxince.intelligentsoul.entity.dto;


import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class QuestionTemplateDetailDTO {


    @NotNull
    private Long questionTemplateId;


    @NotEmpty
    private List<QuestionArrangeDTO> questionArrangeDTOList;



    @NotEmpty
    private List<QuestionDTO> questionDTOList;

    /**
     * 播音员
     */
    private String announcer;


}
