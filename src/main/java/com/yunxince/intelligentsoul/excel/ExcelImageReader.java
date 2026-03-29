package com.yunxince.intelligentsoul.excel;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/26 10:56
 */
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelImageReader {
    public static List<ImageInfo> readExcelData(String filePath, int nameColumn, int genderColumn, int idNumberColumn, short[] imageColumns) {
        List<ImageInfo> personInfoList = new ArrayList<>();
        try {
            File file = new File(filePath);
            XSSFWorkbook book = new XSSFWorkbook(new FileInputStream(file));

            // 遍历所有工作表
            for (Sheet sheet : book) {
                // 从第二行开始读取数据，第一行通常是表头
                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) {
                        continue;
                    }

                    // 读取人名、性别、身份证号
                    String name = getCellValueAsString(row.getCell(nameColumn));
                    String gender = getCellValueAsString(row.getCell(genderColumn));
                    String idNumber = getCellValueAsString(row.getCell(idNumberColumn));

                    byte[] imageData = null;
                    short imageCol = -1;
                    // 查找图片信息
                    XSSFSheet xssSheet = (XSSFSheet) sheet;
                    List<POIXMLDocumentPart> list = xssSheet.getRelations();
                    for (POIXMLDocumentPart part : list) {
                        if (part instanceof XSSFDrawing) {
                            XSSFDrawing drawing = (XSSFDrawing) part;
                            if (drawing != null) {
                                List<XSSFShape> shapes = drawing.getShapes();
                                if (shapes != null) {
                                    for (XSSFShape shape : shapes) {
                                        XSSFClientAnchor anchor = (XSSFClientAnchor) shape.getAnchor();
                                        if (shape instanceof XSSFPicture) {
                                            short c1 = anchor.getCol1();
                                            boolean isTargetColumn = false;
                                            for (short targetCol : imageColumns) {
                                                if (c1 == targetCol && anchor.getRow1() == rowIndex) {
                                                    isTargetColumn = true;
                                                    break;
                                                }
                                            }
                                            if (isTargetColumn) {
                                                XSSFPicture pic = (XSSFPicture) shape;
                                                XSSFPictureData picData = pic.getPictureData();
                                                imageData = picData.getData();
                                                imageCol = c1;
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 创建 PersonInfo 对象并添加到列表中
                    ImageInfo personInfo = new ImageInfo(name, gender, idNumber, imageData, rowIndex, imageCol);
                    personInfoList.add(personInfo);
                }
            }
            book.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return personInfoList;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    public static void main(String[] args) {
        String filePath = "C:\\Users\\37781\\Desktop\\mypho.xlsx";
        int nameColumn = 0; // 假设人名在第一列
        int genderColumn = 1; // 假设性别在第二列
        int idNumberColumn = 3; // 假设身份证号在第三列
        short[] imageColumns = {2}; // 假设图片在第四列

        List<ImageInfo> personInfoList = readExcelData(filePath, nameColumn, genderColumn, idNumberColumn, imageColumns);
        for (ImageInfo personInfo : personInfoList) {
            System.out.println("Name: " + personInfo.getName());
            System.out.println("Gender: " + personInfo.getGender());
            System.out.println("ID Number: " + personInfo.getIdNumber());
            System.out.println("Image Row: " + personInfo.getRow() + ", Image Col: " + personInfo.getCol());
            System.out.println("----------------------");
        }
    }
}