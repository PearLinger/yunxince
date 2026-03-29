package com.yunxince.intelligentsoul.query;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-03-01
*/
@Data
public class AssessmentFilePageQuery {

    private static final long serialVersionUID = 1L;


    /**
    * 传dataTreeId
    */
    @NotNull
    private Long dataTreeId;




}
