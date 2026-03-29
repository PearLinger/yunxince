package com.yunxince.intelligentsoul.enums;


// UserStateEnum类，用于表示用户的状态，包括开启状态和关闭状态
public enum UserStateEnum {
    // ENABLE表示开启状态，对应值为1
    ENABLE(1),
    // DISABLE表示关闭状态，对应值为0
    DISABLE(0);

    private final int value;

    UserStateEnum(int value) {
        this.value = value;
    }

    // 获取枚举对应的值（1或0）
    public int getValue() {
        return value;
    }

    // 根据传入的值（1或0）获取对应的枚举实例，方便在业务中进行转换判断等操作
    public static UserStateEnum fromValue(int value) {
        for (UserStateEnum tokenEnableEnum : UserStateEnum.values()) {
            if (tokenEnableEnum.value == value) {
                return tokenEnableEnum;
            }
        }
        throw new IllegalArgumentException("Invalid value for UserStateEnum: " + value);
    }
}
