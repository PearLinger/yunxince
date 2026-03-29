package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-14
 */
@Data
public class UpperComputerRegisterRequestDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 注册机器uid
     */
    @NotBlank
    private String uid;



}
