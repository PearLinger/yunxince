package com.yunxince.intelligentsoul.dto;

import lombok.Data;


/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 14:18
 */
@Data
public class AiTransferRuleContextDTO {
    private String businessId;
    private Long startTime;
    private AiTransferRulesDataDTO first;

}
