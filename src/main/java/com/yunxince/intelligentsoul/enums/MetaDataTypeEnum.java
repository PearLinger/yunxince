package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum MetaDataTypeEnum {
    SYN_TOKEN("syn_token"),
    ;

    private String value;

    MetaDataTypeEnum(String value) {
        this.value = value;
    }


}
