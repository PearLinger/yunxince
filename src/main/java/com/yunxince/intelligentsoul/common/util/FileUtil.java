package com.yunxince.intelligentsoul.common.util;

import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;


@Slf4j
public class FileUtil {


    /**
     * 获取文件名称
     *
     * @param uploadPath
     * @param assessmentGraphRecordId
     * @param type
     * @return {@link String }
     */
    public static String getFileName(String uploadPath, Long assessmentGraphRecordId, Integer type) {
        // 每个月分一个目录
        String parentDir = SnowflakeIdFactory.extractTimestampToDataStr(assessmentGraphRecordId);
        return Paths.get(uploadPath, parentDir, assessmentGraphRecordId + "_" + type + ".txt").toString();

    }


    /**
     * 将数据追加写入到指定文件中
     *
     * @param fileName 文件名 assessmentGraphRecordId_0 原始数据 assessmentGraphRecordId_1 滤波后数据
     * @param data     要写入的DeviceDataPO对象列表
     * @param isStart  开始时间
     */
    public static void appendDataToFile(boolean isStart, String fileName, List<DeviceDataDTO> data) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            // 使用追加模式写入文件
            for (DeviceDataDTO d : data) {
                if (!isStart) {
                    continue;
                }
                String line = String.format("%d,%f,%f,%f,%f,%f,%f,%f,%f\n", d.getTime(), d.getIr(), d.getRed(), d.getSkinCond(), d.getSkinR(), d.getSkinC(), d.getResp(), d.getMove(), d.getUpdatedSkinC());
                writer.write(line);
            }
        } catch (IOException e) {
            log.error("写入文件 {} 失败", fileName, e);
        }
    }

    /**
     * 从指定文件中读取数据并解析
     *
     * @param fileName
     * @return {@link List }<{@link DeviceDataDTO }>
     */
    public static List<DeviceDataDTO> readDataFromFile(String fileName) {
        List<DeviceDataDTO> deviceDataDTOList = new ArrayList<>(100000);
        long s = System.currentTimeMillis();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            // 一次性读取所有行
            Stream<String> lines = reader.lines();
            long e1 = System.currentTimeMillis();
            log.error("读取耗时:{},{}", fileName, e1 - s);

            // 并行处理每一行数据
            lines.forEach(line -> {
                // 解析每行数据
                String[] data = line.split(",");
                if (data.length == 9) {
                    long time = Long.parseLong(data[0]);
                    Double irValue = parseNullableDouble(data[1]);
                    Double redValue = parseNullableDouble(data[2]);
                    Double skinCondValue = parseNullableDouble(data[3]);
                    Double skinRValue = parseNullableDouble(data[4]);
                    Double skinCValue = parseNullableDouble(data[5]);
                    Double respValue = parseNullableDouble(data[6]);
                    Double moveValue = parseNullableDouble(data[7]);
                    Double updatedSkinCValue = parseNullableDouble(data[8]);

                    DeviceDataDTO d = new DeviceDataDTO(time, irValue, redValue, skinCondValue, skinRValue, skinCValue, respValue, moveValue, updatedSkinCValue);
                    synchronized (deviceDataDTOList) {
                        deviceDataDTOList.add(d);
                    }
                }
            });
            log.error("压缩耗时:{},{}", fileName, System.currentTimeMillis() - e1);
            return deviceDataDTOList;
        } catch (IOException e) {
            log.error("读取文件 {} 失败", fileName, e);
            throw new BizException("ERROR", "ERROR");
        }
    }

    private static Float parseNullableFloat(String value) {
        return "null".equals(value) ? null : Float.parseFloat(value);
    }

    private static Double parseNullableDouble(String value) {
        return "null".equals(value) ? null : Double.parseDouble(value);
    }

}
