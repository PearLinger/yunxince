package com.yunxince.intelligentsoul.service;


import com.yunxince.intelligentsoul.common.DeviceStateEnum;

public interface IDeviceService {
    /**
     * 连接设备
     *
     * @return {@link Integer }
     */
    Integer openDevice(long assessmentGraphRecordId);

    /**
     * 关闭设备
     *
     * @return {@link Integer }
     */
    Integer closeDevice(long assessmentGraphRecordId);


    /**
     * 设备状态
     *
     * @param assessmentGraphRecordId
     * @return {@link String }
     */
    DeviceStateEnum getDeviceState(long assessmentGraphRecordId);

    Integer setFilterCutOff( Double filteringParam);
}
