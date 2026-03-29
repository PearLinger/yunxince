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
 * @since 2025-02-12
 */
@Data
public class DataTreeUpdateDTO {

    private static final long serialVersionUID = 1L;
    @NotNull
    private Long id;

    /**
     * 名称
     */
    @NotBlank
    private String name;

    /**
     * 备注
     */
    private String note;

    /**
     * id 编号后续需要编辑再加
     */
    private String code;


}
