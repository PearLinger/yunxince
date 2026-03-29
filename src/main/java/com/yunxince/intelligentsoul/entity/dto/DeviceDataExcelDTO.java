package com.yunxince.intelligentsoul.entity.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class DeviceDataExcelDTO{

    /**
     * 红外脉搏波
     */
    @ExcelProperty(value = "呼吸波", index = 8)
    private Integer ir;
    /**
     * 红外脉搏波
     */
    @ExcelProperty(value = "呼吸波", index = 4)
    private Integer red;
    /**
     * 呼吸波
     */
    @ExcelProperty(value = "呼吸波", index = 3)
    private Integer resp;
    /**
     * 动作波
     */
    @ExcelProperty(value = "呼吸波", index = 6)
    private Integer move;
    /**
     * 皮导
     */
    @ExcelProperty(value = "呼吸波", index = 7)
    private Integer skinCond;
    /**
     * 皮阻
     */
    @ExcelProperty(value = "呼吸波", index = 5)
    private Integer skinR;
    /**
     * 皮温
     */
    @ExcelProperty(value = "呼吸波", index = 9)
    private Integer skinTemp;

}
