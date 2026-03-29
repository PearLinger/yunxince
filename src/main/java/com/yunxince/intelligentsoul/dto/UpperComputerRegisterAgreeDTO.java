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
public class UpperComputerRegisterAgreeDTO {

    private static final long serialVersionUID = 1L;

    @NotNull
    private Long id;

    /**
     * 是否同意注册并接受数据
     */
    private Boolean agree = false;

}
