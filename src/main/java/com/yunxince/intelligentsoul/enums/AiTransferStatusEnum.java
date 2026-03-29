package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum AiTransferStatusEnum {
    SELECTED(1),
    NO_SELECTED(0),
    ;
    private Integer status;

    AiTransferStatusEnum(Integer status) {
        this.status = status;
    }
}
