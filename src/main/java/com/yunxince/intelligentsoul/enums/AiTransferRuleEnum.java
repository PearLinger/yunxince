package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum AiTransferRuleEnum {
    QUESTION(    "question"),

    ;
    private String ruleType;

    AiTransferRuleEnum(String ruleType) {
        this.ruleType = ruleType;
    }
}
