package com.yunxince.intelligentsoul.common.util;

import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import org.apache.avro.Schema;
import org.apache.avro.file.CodecFactory;
import org.apache.avro.file.DataFileReader;
import org.apache.avro.file.DataFileWriter;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumReader;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据文件大小减小很多
 *
 * @author tangsq
 * @date 2025/02/14
 */
public class AvroSerializerUtil {

    /**
     * 将 DeviceDataDTO 列表序列化为 Avro 文件
     *
     * @param deviceDataDTOList     数据列表
     * @param dataTreeId            节点 ID
     * @param assessmentUserId      评估用户 ID
     * @param assessmentGraphDataId 评估图表数据 ID
     * @param uploadPath            文件存储地址(相对项目运行位置最好)
     * @return {@link String} 相对路径
     * @throws IOException 如果文件操作失败
     */
    public static String serialize(String uploadPath, List<DeviceDataDTO> deviceDataDTOList, long dataTreeId, long assessmentUserId, long assessmentGraphDataId) throws IOException {
        // 创建存储路径
        String filePath = Paths.get(uploadPath, String.valueOf(dataTreeId), String.valueOf(assessmentUserId), assessmentGraphDataId + ".avro").toString();
        File file = new File(filePath);
        file.getParentFile().mkdirs(); // 创建父目录
        // 获取 Avro Schema
        Schema schema = DeviceDataDTO.getSchema();

        // 使用 try-with-resources 确保资源被正确关闭
        try (DataFileWriter<GenericRecord> dataFileWriter = new DataFileWriter<GenericRecord>(new GenericDatumWriter<>(schema)).setCodec(CodecFactory.bzip2Codec())) {
            // 使用 bzip2 编解码器
            dataFileWriter.create(schema, file);
            // 将 DeviceDataDTO 转换为 GenericRecord 并写入文件
            for (DeviceDataDTO deviceDataDTO : deviceDataDTOList) {
                GenericRecord record = getGenericRecord(deviceDataDTO, schema);
                dataFileWriter.append(record);
            }
        }
        // 返回除去 uploadPath 的相对路径
        return StringUtil.normalizePath(Paths.get(String.valueOf(dataTreeId), String.valueOf(assessmentUserId), assessmentGraphDataId + ".avro").toString());
    }

    @NotNull
    private static GenericRecord getGenericRecord(DeviceDataDTO deviceDataDTO, Schema schema) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("time", deviceDataDTO.getTime());
        record.put("ir", deviceDataDTO.getIr());
        record.put("red", deviceDataDTO.getRed());
        record.put("skinCond", deviceDataDTO.getSkinCond());
        record.put("skinR", deviceDataDTO.getSkinR());
        record.put("skinC", deviceDataDTO.getSkinC());
        record.put("resp", deviceDataDTO.getResp());
        record.put("move", deviceDataDTO.getMove());
        record.put("updatedSkinC", deviceDataDTO.getUpdatedSkinC());
        return record;
    }

    /**
     * 从 Avro 文件中反序列化为 DeviceDataDTO 列表
     *
     * @param uploadPath   文件存储地址(相对项目运行位置最好)
     * @param relativePath 相对路径
     * @return DeviceDataDTO 列表
     * @throws IOException 如果文件操作失败
     */
    public static List<DeviceDataDTO> deserialize(String uploadPath, String relativePath) throws IOException {
        // 创建存储路径
        String filePath = Paths.get(uploadPath, relativePath).toString();
        File file = new File(filePath);
        // 获取 Avro Schema
        Schema schema = DeviceDataDTO.getSchema();

        // 使用 try-with-resources 确保资源被正确关闭
        try (DataFileReader<GenericRecord> dataFileReader = new DataFileReader<>(file, new GenericDatumReader<>(schema))) {
            List<DeviceDataDTO> deviceDataDTOList = new ArrayList<>();

            // 读取 GenericRecord 并转换为 DeviceDataDTO
            GenericRecord record;
            while (dataFileReader.hasNext()) {
                record = dataFileReader.next();
                DeviceDataDTO deviceDataDTO = new DeviceDataDTO();
                deviceDataDTO.setTime((Long) record.get("time"));
                deviceDataDTO.setIr((Double) record.get("ir"));
                deviceDataDTO.setRed((Double) record.get("red"));
                deviceDataDTO.setSkinCond((Double) record.get("skinCond"));
                deviceDataDTO.setUpdatedSkinC((Double) record.get("updatedSkinC"));
                deviceDataDTO.setSkinR((Double) record.get("skinR"));
                deviceDataDTO.setSkinC((Double) record.get("skinC"));
                deviceDataDTO.setResp((Double) record.get("resp"));
                deviceDataDTO.setMove((Double) record.get("move"));
                deviceDataDTOList.add(deviceDataDTO);
            }
            return deviceDataDTOList;
        }
    }

    /**
     * 读取文件内容为字符串
     *
     * @param filePath 文件路径
     * @return 文件内容
     * @throws IOException 如果文件操作失败
     */
    public static String readFileToString(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    public static void main(String[] args) throws IOException {
        System.out.println(  Paths.get("tmp", "yunxince").toFile().exists());


        // 从文件读取 JSON 数据
//        String jsonData = readFileToString("C:\\Users\\tangsq\\Desktop\\新建文本文档 (3).txt");

        System.out.println("1335624704869797991\\1335624704869797999\\1335692638086500352.avro".replace("\\", "/"));

//        // 将 JSON 数据转换为 DeviceDataDTO 列表
//        List<DeviceDataDTO> data = JsonUtils.fromJson(jsonData, new TypeReference<List<DeviceDataDTO>>() {
//        });
//
//        long start = System.currentTimeMillis();
//        // 序列化为 Avro 文件
//        serialize("", data, 123, 222, 111);
//        long end = System.currentTimeMillis();
//        System.out.println("序列化耗时：" + (end - start) + "毫秒");
//
//        // 反序列化 Avro 文件
//        List<DeviceDataDTO> deserializedData = deserialize("", "");
//        System.out.println("反序列化数据: " + deserializedData);
    }


}