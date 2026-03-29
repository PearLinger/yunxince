package com.yunxince.intelligentsoul.utils;

import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.entity.po.DeviceDataPO;

import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.GRAPH_DATA_TYPE;

public class LowPassFilterUtil {


    /**
     * 上次低通滤波值
     */
    private float lastSkinCondLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private float lastTempLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private float lastIrValueLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private float lastRedValueLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private float lastRespValueLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private float lastMoveValueLowPassFilterValue = 0f;
    /**
     * 上次低通滤波值
     */
    private double lastSkinRLowPassFilterValue = 0;


    /**
     * 低通滤波系数
     */
    float filterFactor = 0.98f;


    public DeviceDataPO lowPassFilter(DeviceDataPO deviceDataPO) {
        lastSkinCondLowPassFilterValue = filterFactor * lastSkinCondLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getSkinCond();
        lastTempLowPassFilterValue = filterFactor * lastTempLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getSkinTemp();
        lastIrValueLowPassFilterValue = filterFactor * lastIrValueLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getIr();
        lastRedValueLowPassFilterValue = filterFactor * lastRedValueLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getRed();
        lastRespValueLowPassFilterValue = filterFactor * lastRespValueLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getResp();
        lastMoveValueLowPassFilterValue = filterFactor * lastMoveValueLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getMove();
        lastSkinRLowPassFilterValue = filterFactor * lastSkinRLowPassFilterValue + (1 - filterFactor) * deviceDataPO.getSkinR();

        DeviceDataPO deviceDataLowPassFilter = new DeviceDataPO();
        deviceDataLowPassFilter.setId(SnowflakeIdFactory.SNOW.nextId());
        deviceDataLowPassFilter.setAssessmentGraphRecordId(deviceDataPO.getAssessmentGraphRecordId());
        deviceDataLowPassFilter.setIr(lastIrValueLowPassFilterValue);
        deviceDataLowPassFilter.setRed(lastRedValueLowPassFilterValue);
        deviceDataLowPassFilter.setResp(lastRespValueLowPassFilterValue);
        deviceDataLowPassFilter.setMove(lastMoveValueLowPassFilterValue);
        deviceDataLowPassFilter.setSkinCond(lastSkinCondLowPassFilterValue);
        deviceDataLowPassFilter.setSkinR(lastSkinRLowPassFilterValue);
        deviceDataLowPassFilter.setSkinTemp(lastTempLowPassFilterValue);
        deviceDataLowPassFilter.setTime(deviceDataPO.getTime());
        deviceDataLowPassFilter.setType(GRAPH_DATA_TYPE);
        return deviceDataLowPassFilter;
    }
}
