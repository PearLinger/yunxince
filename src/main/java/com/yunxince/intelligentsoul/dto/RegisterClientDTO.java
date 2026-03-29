package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/2/13 0:41
 */
@Data
public class RegisterClientDTO {
    @NotBlank(message = "服务器url不能为空")
    private String url;
}
