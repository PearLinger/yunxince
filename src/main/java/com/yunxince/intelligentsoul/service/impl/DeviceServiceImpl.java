package com.yunxince.intelligentsoul.service.impl;

import com.yunxince.intelligentsoul.common.BizException;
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

    private MockDeviceSession mockDeviceSession;

    @Resource
    private MyWebSocket myWebSocket;

    @Value("${file.path}")
    private String uploadPath;

    @Value("${device.mock.enabled:false}")
    private boolean mockEnabled;

    @Value("${device.mock.source-record-id:1343362478976798720}")
    private long mockSourceRecordId;

    @Override
    public synchronized Integer openDevice(long assessmentGraphRecordId) {
        closeCurrentSession();
        if (mockEnabled) {
            mockDeviceSession = new MockDeviceSession(assessmentGraphRecordId, mockSourceRecordId, uploadPath, myWebSocket);
            return mockDeviceSession.openDevice();
        }
        serialCommonService = new SerialCommonUtil(assessmentGraphRecordId, uploadPath, myWebSocket, deviceDataToDbExecutor, deviceDataToViewExecutor);
        serialCommonService.openDevice();
        return OK;
    }

    @Override
    public synchronized Integer closeDevice(long assessmentGraphRecordId) {
        if (mockEnabled) {
            if (mockDeviceSession == null) {
                return OK;
            }
            mockDeviceSession.closeDevice();
            if (mockDeviceSession.getAssessmentGraphRecordId() != assessmentGraphRecordId) {
                log.error("当前测评数据错误");
                throw new RuntimeException("当前测评数据错误");
            }
            mockDeviceSession = null;
            return OK;
        }
        if (serialCommonService == null) {
            return OK;
        }
        serialCommonService.closeDevice();
        if (serialCommonService.getAssessmentGraphRecordId() != assessmentGraphRecordId) {
            log.error("当前测评数据错误");
            throw new RuntimeException("当前测评数据错误");
        }
        serialCommonService = null;
        return OK;
    }

    @Override
    public DeviceStateEnum getDeviceState(long assessmentGraphRecordId) {
        if (mockEnabled) {
            if (mockDeviceSession == null) {
                return DEVICE_NO_CONN;
            }
            return mockDeviceSession.getDeviceState();
        }
        if (serialCommonService == null) {
            return DEVICE_NO_CONN;
        }
        return serialCommonService.getDeviceState();
    }

    @Override
    public Integer setFilterCutOff(Double filteringParam) {
        if (mockEnabled) {
            if (mockDeviceSession == null) {
                throw new BizException("DEVICE_NOT_EXIST", "未检测到设备");
            }
            return mockDeviceSession.setFilterCutOff(filteringParam);
        }
        return serialCommonService.setFilterCutOff(filteringParam);
    }

    private void closeCurrentSession() {
        if (mockDeviceSession != null) {
            mockDeviceSession.closeDevice();
            mockDeviceSession = null;
        }
        if (serialCommonService != null) {
            serialCommonService.closeDevice();
            serialCommonService = null;
        }
    }
}
