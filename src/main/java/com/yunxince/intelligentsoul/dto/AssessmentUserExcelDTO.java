package com.yunxince.intelligentsoul.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class AssessmentUserExcelDTO {

    @ExcelProperty(value = "姓名", index = 0)
    private String name;

    @ExcelProperty(value = "性别", index = 1)
    private String sex;


    @ExcelProperty(value = "身份证号", index = 2)
    private String certCode;
}
