package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/2/18 23:10
 */
@Data
public class ConfigAddServerDTO {
    /**
     * 远程服务器地址
     */
    private String url;

    private String note;
}
