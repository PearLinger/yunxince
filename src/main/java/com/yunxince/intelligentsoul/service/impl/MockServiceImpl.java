package com.yunxince.intelligentsoul.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.entity.po.DeviceDataPO;
import com.yunxince.intelligentsoul.mapper.DeviceDataMapper;
import com.yunxince.intelligentsoul.utils.LowPassFilterUtil;
import com.yunxince.intelligentsoul.ws.MyWebSocket;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.GRAPH_DATA_TYPE;


@Service
public class MockServiceImpl {

    @Resource
    private MyWebSocket myWebSocket;

    @Resource
    private DeviceDataMapper deviceDataMapper;


    @PostConstruct
    public void run() {
        new Thread(() -> {
            List<DeviceDataPO> deviceDataPOList = deviceDataMapper.selectList(new LambdaQueryWrapper<DeviceDataPO>()
                    .eq(DeviceDataPO::getAssessmentGraphRecordId, 1343362478976798720L)
                    .eq(DeviceDataPO::getType, GRAPH_DATA_TYPE)
                    .gt(DeviceDataPO::getTime, 0L)
                    .lt(DeviceDataPO::getTime, Long.MAX_VALUE).orderByAsc(DeviceDataPO::getTime));
            while (true) {
                try {
                    for (DeviceDataPO deviceDataPO : deviceDataPOList) {
                        deviceDataPO.setTime(System.currentTimeMillis());
                        myWebSocket.sendToView(1343362478976798720L, JsonUtils.toJson(Collections.singleton(deviceDataPO)));
                        Thread.sleep(40);
                    }
                } catch (Exception e) {

                }

            }
        }).start();
    }


//    private void doHandleFrameData(LowPassFilterUtil lowPassFilterUtil1, DeviceDataPO deviceDataPO) {
//        DeviceDataPO deviceDataLowPassFilter = lowPassFilterUtil1.lowPassFilter(deviceDataPO);
//        deviceDataMapper.batchInsert(Collections.singletonList(deviceDataLowPassFilter));
//    }
}
