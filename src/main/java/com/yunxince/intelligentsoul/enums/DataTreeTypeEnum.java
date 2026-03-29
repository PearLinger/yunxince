package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum DataTreeTypeEnum {
    project("project"),
    ;

    private String value;

    DataTreeTypeEnum(String value) {
        this.value = value;
    }


}
