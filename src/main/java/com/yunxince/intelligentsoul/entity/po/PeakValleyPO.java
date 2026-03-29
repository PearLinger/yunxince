package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("peak_valley")
@Data
public class PeakValleyPO {

    @TableId
    private Long id;


    private Long updateTime;

    private String peakValley;

    private Long assessmentGraphDataId;


}
