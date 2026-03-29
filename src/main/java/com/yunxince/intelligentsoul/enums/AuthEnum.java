package com.yunxince.intelligentsoul.enums;

import lombok.Getter;

@Getter
public enum AuthEnum {
    //0禁止 1可编辑 2可删除 3可删除可编辑
    BAN(0),  EDIT(1), DELETE(2), EDIT_DELETE(3);

    private int value;

    AuthEnum(int value) {
        this.value = value;
    }

    public  static Boolean delete(Integer value) {
        if (value == null) {
            return true;
        }
        return value.equals(AuthEnum.DELETE.value)  || value.equals(AuthEnum.EDIT_DELETE.value);
    }




}
