package com.yunxince.intelligentsoul.vo;

import lombok.Data;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/7 21:53
 */
@Data
public class CheckTokenValidVO {
    private Boolean valid;
    /**
     * token检查结果返回信息
     */
    private String msg;
}
