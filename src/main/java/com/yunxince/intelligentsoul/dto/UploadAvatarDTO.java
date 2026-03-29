package com.yunxince.intelligentsoul.dto;

import lombok.Data;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/3/3 22:00
 */
@Data
public class UploadAvatarDTO {
    /**
     * base64编码的图片数据
     */
    private String baseText;
    /**
     * 测评人id
     */
    private Long assessmentUserId;
}
