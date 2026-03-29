package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-04-03
 */
@Data
public class AiTransferRulesMp3MoveDTO {

    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @NotNull
    private Long id;

    /**
     * 1上移,2下移
     */
    @NotNull
    private Integer moveType;


}
