package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum FileTypeEnum {
    //头像
    AVATAR("avatar"),

    BASE64_AVATAR("base64_avatar"),
    //附件
    FILE("file")

    ;

    private String value;

    FileTypeEnum(String value) {
        this.value = value;
    }
}
