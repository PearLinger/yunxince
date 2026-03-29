package com.yunxince.intelligentsoul.dto;

import com.alibaba.excel.annotation.ExcelProperty;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/25 22:25
 */
public class AssessmentUserImportDTO {
    //@ExcelProperty(value = "姓名", index = 0)
    //private String name;
    //@ExcelProperty(value = "性别", index = 1)
    //private String gender;
    //@ExcelProperty(value = "照片", index = 2)
    //private String photoPath;
    //private byte[] photo;

    private String name;
    private String gender;
    private byte[] photo;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public void setPhoto(byte[] photo) {
        this.photo = photo;
    }



    @Override
    public String toString() {
        return "ExcelData{" +
                "name='" + name + '\'' +
                ", gender='" + gender + '\'' +
                ", photo.length=" + (photo != null ? photo.length : 0) +
                '}';
    }
}
