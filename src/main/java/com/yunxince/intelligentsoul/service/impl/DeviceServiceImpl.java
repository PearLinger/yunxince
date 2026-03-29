package com.yunxince.intelligentsoul.service.impl;

import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.common.util.SerialCommonUtil;
import com.yunxince.intelligentsoul.service.IDeviceService;
import com.yunxince.intelligentsoul.ws.MyWebSocket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static com.yunxince.intelligentsoul.common.CommonConstant.OK;
import static com.yunxince.intelligentsoul.common.DeviceStateEnum.DEVICE_NO_CONN;


@Slf4j
@Service
public class DeviceServiceImpl implements IDeviceService {

    ExecutorService deviceDataToDbExecutor = new ThreadPoolExecutor(5, 5, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    ExecutorService deviceDataToViewExecutor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());

    private SerialCommonUtil serialCommonService;

    @Resource
    private MyWebSocket myWebSocket;

    @Value("${file.path}")
    private String uploadPath;


    @Override
    public synchronized Integer openDevice(long assessmentGraphRecordId) {
        if (serialCommonService != null) {
            serialCommonService.closeDevice();
        }
        serialCommonService = new SerialCommonUtil(assessmentGraphRecordId, uploadPath, myWebSocket, deviceDataToDbExecutor, deviceDataToViewExecutor);
        serialCommonService.openDevice();
        return OK;
    }

    @Override
    public synchronized Integer closeDevice(long assessmentGraphRecordId) {
        if (serialCommonService == null) {
            return OK;
        }
        serialCommonService.closeDevice();
        if (serialCommonService.getAssessmentGraphRecordId() != assessmentGraphRecordId) {
            log.error("当前测试数据错误");
            throw new RuntimeException("当前测试数据错误");
        }
        return OK;
    }

    @Override
    public DeviceStateEnum getDeviceState(long assessmentGraphRecordId) {
        if (serialCommonService == null) {
            return DEVICE_NO_CONN;
        }
        return serialCommonService.getDeviceState();
    }

    @Override
    public Integer setFilterCutOff(Double filteringParam) {
        return serialCommonService.setFilterCutOff(filteringParam);
    }
}
