package com.yunxince.intelligentsoul.excel;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/26 10:56
 */
import lombok.Data;

import java.io.Serializable;

@Data
public class ImageInfo implements Serializable {
    private String name;
    private String gender;
    private String idNumber;
    private byte [] imageData;
    private int row;
    private short col;
    public ImageInfo(String name, String gender, String idNumber, byte[] imageData, int row, short col) {
        this.name = name;
        this.gender = gender;
        this.idNumber = idNumber;
        this.imageData = imageData;
        this.row = row;
        this.col = col;
    }
    // Getters and Setters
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
    public String getIdNumber() {
        return idNumber;
    }
    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }
    public byte[] getImageData() {
        return imageData;
    }
    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }
    public int getRow() {
        return row;
    }
    public void setRow(int row) {
        this.row = row;
    }
    public short getCol() {
        return col;
    }
    public void setCol(short col) {
        this.col = col;
    }
}