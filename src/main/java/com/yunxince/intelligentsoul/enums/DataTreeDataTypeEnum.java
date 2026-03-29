package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum DataTreeDataTypeEnum {
    //设备
    UPPER_COMPUTER("upper_computer"),
    //人员
    PEOPLE("people"),
    //案件
    CRIMINAL("criminal"),
    //普通节点
    ORDINARY("ordinary"),
    ;

    private String value;

    DataTreeDataTypeEnum(String value) {
        this.value = value;
    }


}
