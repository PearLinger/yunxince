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
 * @since 2025-01-14
 */
@Data
public class UpperComputerRegisterReqDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @NotNull
    private Long id;

    /**
     * 注册机器名称
     */
    @NotBlank
    private String name;



}
