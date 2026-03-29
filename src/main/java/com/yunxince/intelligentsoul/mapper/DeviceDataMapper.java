package com.yunxince.intelligentsoul.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunxince.intelligentsoul.entity.po.DeviceDataPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DeviceDataMapper  extends BaseMapper<DeviceDataPO> {

    Integer batchInsert(@Param("list") List<DeviceDataPO> sendDataList);
}