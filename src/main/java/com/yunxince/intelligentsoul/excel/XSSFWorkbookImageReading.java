package com.yunxince.intelligentsoul.excel;

import org.apache.commons.io.FileUtils;
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/26 10:55
 */

public class XSSFWorkbookImageReading {
    public static void main(String[] args) {
        try {
            File file = new File("your_file_path.xlsx");
            // 配置要读取图片的列
            short[] targetColumns = {0, 1}; // 这里可以根据需要修改列号
            XSSFWorkbook book = new XSSFWorkbook(new FileInputStream(file));

            // 方式2 获取sheet数量，直接遍历读取每个工作表数据
            for (Sheet sheet : book) {
                XSSFSheet xssSheet = (XSSFSheet) sheet;
                List<POIXMLDocumentPart> list = xssSheet.getRelations();
                for (POIXMLDocumentPart part : list) {
                    if (part instanceof XSSFDrawing) {
                        // 获取工作表中绘图包
                        XSSFDrawing drawing = (XSSFDrawing) part;
                        if (drawing != null) {
                            // 获取所有图像形状
                            List<XSSFShape> shapes = drawing.getShapes();
                            if (shapes != null) {
                                // 遍历所有形状
                                for (XSSFShape shape : shapes) {
                                    // 获取形状在工作表中的顶点位置信息（anchor锚点）
                                    XSSFClientAnchor anchor = (XSSFClientAnchor) shape.getAnchor();
                                    if (shape instanceof XSSFPicture) {
                                        // 检查形状所在列是否在目标列中
                                        short c1 = anchor.getCol1();
                                        boolean isTargetColumn = false;
                                        for (short targetCol : targetColumns) {
                                            if (c1 == targetCol) {
                                                isTargetColumn = true;
                                                break;
                                            }
                                        }
                                        if (isTargetColumn) {
                                            // 形状获取对应的图片数据
                                            XSSFPicture pic = (XSSFPicture) shape;
                                            XSSFPictureData picData = pic.getPictureData();
                                            int r1 = anchor.getRow1();
                                            String key = r1 + "行," + c1 + "列";
                                            // 保存图片到本地
                                            byte[] data = picData.getData();
                                            // 文件扩展名
                                            String suffix = picData.suggestFileExtension();
                                            File dir = new File("E:/project/frontend/img2007/");
                                            if (!dir.exists()) {
                                                dir.mkdirs();
                                            }
                                            FileUtils.writeByteArrayToFile(new File(dir.getPath() + "/" + key + "." + suffix), data);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            book.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}