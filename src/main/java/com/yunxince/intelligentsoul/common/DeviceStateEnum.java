package com.yunxince.intelligentsoul.common;


import lombok.Getter;

@Getter
public enum DeviceStateEnum {

    DEVICE_NO_CONN("DEVICE_NO_CONN", "设备未连接"),
    SERIAL_PORT_NOT_OPEN("SERIAL_PORT_NOT_OPEN", "串口未打开"),
    OPEN_OK("OK", "设备连接正常");
    private final String code;
    private final String msg;

    DeviceStateEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }


}
