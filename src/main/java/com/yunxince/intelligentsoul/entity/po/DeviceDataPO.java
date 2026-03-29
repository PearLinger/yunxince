package com.yunxince.intelligentsoul.entity.po;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("device_data")
@Data
public class DeviceDataPO {

    /**
     * 主键id
     */
    private long id;

    /**
     * 时间ms
     */
    private long time;

    /**
     * 红外脉搏波
     */
    private float ir;
    /**
     * 红外脉搏波
     */
    private float red;
    /**
     * 呼吸波
     */
    private float resp;
    /**
     * 动作波
     */
    private float move;
    /**
     * 皮导
     */
    private float skinCond;
    /**
     * 皮阻
     */
    private double skinR;
    /**
     * 皮温
     */
    private float skinTemp;
    /**
     * 所属测评记录
     */
    private long assessmentGraphRecordId;

    /**
     * 是否是矫正过的数据
     */
    private int type;

}
