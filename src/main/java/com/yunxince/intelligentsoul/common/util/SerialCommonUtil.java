package com.yunxince.intelligentsoul.common.util;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.device.USBMulAIV8Library;
import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import com.yunxince.intelligentsoul.ws.MyWebSocket;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.stream.Stream;

import static com.yunxince.intelligentsoul.common.DeviceStateEnum.*;
import static com.yunxince.intelligentsoul.common.util.FileUtil.appendDataToFile;
import static com.yunxince.intelligentsoul.common.util.RealTimeFilter.calculateMeanAbsPlusEight;
import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.GRAPH_DATA_TYPE;
import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.ORIGINAL_DATA_TYPE;


@Slf4j
public class SerialCommonUtil {

    private SerialPort SERIAL_PORT = null;

    private final byte[] DATA_FRAME = new byte[170];

    private Integer startIndex = 0;

    private final ExecutorService deviceDataToDbExecutor;

    private final ExecutorService deviceDataToViewExecutor;

    private final MyWebSocket myWebSocket;

    private final long assessmentGraphRecordId;

    private final List<DeviceDataDTO> GRAPH_DATA_CACHE = new ArrayList<>(1000);

    private final List<DeviceDataDTO> ORIGINAL_DATA_CACHE = new ArrayList<>(5000);

    private final String originalDataFileName;

    private final String graphDataFileName;

    private final double[] SKIN_COND_LIST = new double[50];
    private int skin_index = 0;

    RealTimeFilter realTimeFilter = new RealTimeFilter(0.6, 7.2, 50, 2);

    public static volatile boolean IS_START = false;


    public SerialCommonUtil(long assessmentGraphRecordId, String uploadPath, MyWebSocket myWebSocket, ExecutorService deviceDataToDbExecutor, ExecutorService deviceDataToViewExecutor) {
        this.myWebSocket = myWebSocket;
        this.deviceDataToDbExecutor = deviceDataToDbExecutor;
        this.deviceDataToViewExecutor = deviceDataToViewExecutor;
        this.assessmentGraphRecordId = assessmentGraphRecordId;
        this.graphDataFileName = FileUtil.getFileName(uploadPath, assessmentGraphRecordId, GRAPH_DATA_TYPE);
        this.originalDataFileName = FileUtil.getFileName(uploadPath, assessmentGraphRecordId, ORIGINAL_DATA_TYPE);
        ensureDirectoryFileExists(this.graphDataFileName);
        ensureDirectoryFileExists(this.originalDataFileName);
    }

    public long getAssessmentGraphRecordId() {
        return this.assessmentGraphRecordId;
    }

    public DeviceStateEnum getDeviceState() {
        if (SERIAL_PORT == null) {
            return DEVICE_NO_CONN;
        }
        if (!SERIAL_PORT.isOpen()) {
            return SERIAL_PORT_NOT_OPEN;
        }
        return OPEN_OK;
    }

    private void ensureDirectoryFileExists(String pathFile) {
        // 将字符串路径转换为Path对象
        Path path = Paths.get(pathFile);
        try {
            // 创建父目录（如果不存在）
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new BizException("WRITE_FILE_ERROR", "写入文件错误");
        }
    }

    int startNum = 0;
    int n = 0;


    /**
     * 打开设备
     *
     * @return {@link Integer}
     */
    public Integer openDevice() {
        SerialPort[] serialPorts = SerialPort.getCommPorts();
        for (SerialPort serialPort : serialPorts) {
            // 找到端口
            if (serialPort.getProductID() == 0x6001 && serialPort.getVendorID() == 0x0403) {
                SERIAL_PORT = serialPort;
            }
        }

        if (SERIAL_PORT == null) {
            throw new BizException("DEVICE_NOT_EXIST", "未检测到设备");
        }

        // init
        USBMulAIV8Library.LIBRARY.lying_init();

        SERIAL_PORT.setBaudRate(115200); // 设置波特率
        SERIAL_PORT.setNumDataBits(8);    // 数据位
        SERIAL_PORT.setNumStopBits(1);    // 停止位
        SERIAL_PORT.setParity(SerialPort.NO_PARITY); // 校验位
        log.debug("串口已打开: {}", SERIAL_PORT.getSystemPortName());

        if (!SERIAL_PORT.isOpen() && !SERIAL_PORT.openPort()) {
            log.debug("无法打开串口: {}", SERIAL_PORT.getSystemPortName());
            throw new BizException("OPEN_PORT_FAIL", "串口打开失败");
        }

        SERIAL_PORT.addDataListener(new SerialPortDataListener() {
            @Override
            public int getListeningEvents() {
                //返回要监听的事件类型，以供回调函数使用。可发回的事件包括：SerialPort.LISTENING_EVENT_DATA_AVAILABLE，SerialPort.LISTENING_EVENT_DATA_WRITTEN,SerialPort
                // .LISTENING_EVENT_DATA_RECEIVED。分别对应有数据在串口（不论是读的还是写的），有数据写入串口，从串口读取数据。如果AVAILABLE和RECEIVED同时被监听，优先触发RECEIVED
                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {
                if (event.getEventType() != SerialPort.LISTENING_EVENT_DATA_AVAILABLE) {
                    return;
                }
                //同样使用循环读取法读取所有数据
                while (SERIAL_PORT.bytesAvailable() != 0) {
                    byte[] newData = new byte[SERIAL_PORT.bytesAvailable()];
                    int numRead = SERIAL_PORT.readBytes(newData, newData.length);
                    if (numRead <= 0) {
                        log.warn("数据为空");
                        return;
                    }
                    long start = System.currentTimeMillis();
                    handleDataToFrameData(start, assessmentGraphRecordId, newData);
                    log.debug("耗时:{},字节长度:{}", System.currentTimeMillis() - start, newData.length);
                }
            }
        });
        OutputStream outputStream = SERIAL_PORT.getOutputStream();
        try {
            outputStream.write(0x31);
            outputStream.flush();
            outputStream.write(0xB1);
            outputStream.flush();
            outputStream.close();
            startNum = 0;
            n = 0;
        } catch (Exception e) {

            throw new RuntimeException("INIT_FAIL");
        }

        return 1;

    }

    /**
     * 关闭设备
     *
     * @return {@link Integer }
     */
    public Integer closeDevice() {
        if (SERIAL_PORT == null) {
            return 1;
        }
        if (!SERIAL_PORT.isOpen()) {
            return 0;
        }
        OutputStream outputStream = SERIAL_PORT.getOutputStream();
        try {
            outputStream.write(0x32);
            outputStream.flush();
            outputStream.close();
        } catch (IOException e) {
            log.error("写入结束指令失败");
        }

        if (SERIAL_PORT.closePort()) {
            System.out.println("串口已关闭");
        } else {
            System.out.println("无法关闭串口");
        }
        return 1;
    }

    /**
     * 0 未开始
     * 1 开始
     */
    private Integer dataIndex = 0;

    private byte lastData = 0;

    /**
     * 将受到的数据转换为一帧有效数据
     *
     * @param assessmentGraphRecordId
     * @param newData
     */
    public void handleDataToFrameData(long time, long assessmentGraphRecordId, byte[] newData) {
        log.debug("\n\n\n\n");
        log.debug("=======================================================================\n");
        if (newData.length == 0) {
            return;
        }
        List<byte[]> frameDataList = new ArrayList<>();
        log.debug("当前读取原始数据(长度{}),数据:{}", newData.length, bytesToHex(newData));
        for (byte newDatum : newData) {
            if (lastData == (byte) 0xFF && newDatum == (byte) 0xF6) {
                dataIndex = 2;
                DATA_FRAME[0] = (byte) 0xFF;
                DATA_FRAME[1] = (byte) 0xF6;
                lastData = newDatum;
                continue;
            }

            if (dataIndex >= 2 && dataIndex <= 169) {
                DATA_FRAME[dataIndex++] = newDatum;
                if (dataIndex == 169) {
                    frameDataList.add(DATA_FRAME.clone());
                    dataIndex = 0;
                }
            }
            lastData = newDatum;
        }
        if (frameDataList.isEmpty()) {
            return;
        }
        long startTime = time - (frameDataList.size() - 1) * 20L;
        for (byte[] frameData : frameDataList) {
            try {
                log.debug("当前帧数据{},v:{}", bytesToHex(frameData), v);
                doHandleFrameDataToFile(startTime, assessmentGraphRecordId, frameData);
            } catch (Exception e) {
                log.error("ERROR:", e);
            }

            startTime = startTime + 2;
        }
    }


    List<Double> srList = new ArrayList<>();
    double v = 1;

    /**
     * 将数据顺序写入文件
     *
     * @param time                    时间
     * @param assessmentGraphRecordId 测评记录id
     * @param data                    数据
     */
    private void doHandleFrameDataToFile(long time, long assessmentGraphRecordId, byte[] data) {
        startNum++;
        if (startNum <= 120) {
            return;
        }

        final Pointer ir = new Memory(20L * Native.getNativeSize(Double.TYPE));
        final Pointer red = new Memory(20L * Native.getNativeSize(Double.TYPE));

        final Pointer gsr = new Memory(8L * Native.getNativeSize(Double.TYPE));
        final Pointer skinR = new Memory(8L * Native.getNativeSize(Double.TYPE));
        final Pointer skinC = new Memory(8L * Native.getNativeSize(Double.TYPE));
        final Pointer updatedSkinC = new Memory(8L * Native.getNativeSize(Double.TYPE));

        final Pointer resp = new Memory(8L * Native.getNativeSize(Double.TYPE));
        final Pointer move = new Memory(8L * Native.getNativeSize(Double.TYPE));


        USBMulAIV8Library.LIBRARY.lying_data_trans(data, 170, ir, red, gsr, skinR, skinC, resp, move, updatedSkinC);
        Pair<DeviceDataDTO, List<DeviceDataDTO>> pair = parseData(time, ir, red, gsr, skinR, skinC, resp, move, updatedSkinC);

        for (DeviceDataDTO deviceDataDTO : pair.getRight()) {
            if (deviceDataDTO.getSkinR() != null) {
                srList.add(deviceDataDTO.getSkinR());
            }
        }
        if (startNum <= 145) {
            if (startNum == 145) {
                v = srList.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
                OutputStream outputStream = SERIAL_PORT.getOutputStream();
                try {
                    outputStream.write(0xB2);
                    outputStream.flush();
                    outputStream.close();
                } catch (Exception e) {
                    throw new RuntimeException("INIT_FAIL");
                }
                return;
            }
            return;
        }

        for (DeviceDataDTO deviceDataDTO : pair.getRight()) {
            if (deviceDataDTO.getSkinR() != null) {
                deviceDataDTO.setSkinR(deviceDataDTO.getSkinR() * 50.0 / v);
            }
        }


        DeviceDataDTO deviceDataDTO = pair.getKey();
        log.info("deviceDataDTO:{}", deviceDataDTO);
        List<DeviceDataDTO> deviceDataDTOList = pair.getValue();
        deviceDataToViewExecutor.submit(() -> myWebSocket.sendToView(assessmentGraphRecordId,JsonUtils.toJson(Collections.singleton(deviceDataDTO))));

        GRAPH_DATA_CACHE.add(deviceDataDTO);
        ORIGINAL_DATA_CACHE.addAll(deviceDataDTOList);
        if (GRAPH_DATA_CACHE.size() == 20) {
            // 延迟400ms关闭丢弃最后20条
            List<DeviceDataDTO> tempList1 = new ArrayList<>(GRAPH_DATA_CACHE);
            List<DeviceDataDTO> tempList2 = new ArrayList<>(ORIGINAL_DATA_CACHE);
            GRAPH_DATA_CACHE.clear();
            ORIGINAL_DATA_CACHE.clear();
//            deviceDataToViewExecutor.submit(() -> myWebSocket.sendToView(assessmentGraphRecordId, JsonUtils.toJson(tempList1)));
            deviceDataToDbExecutor.submit(() -> appendDataToFile(IS_START, graphDataFileName, tempList1));
            deviceDataToDbExecutor.submit(() -> appendDataToFile(IS_START, originalDataFileName, tempList2));
        }
    }


    /**
     * 解析数据
     *
     * @param time 时间
     * @param ir   红外
     * @param red  红光
     * @param resp 呼吸
     * @param move 动作
     * @param gsr  皮电
     * @param temp 温度
     * @return {@link Pair }<{@link DeviceDataDTO }, {@link List }<{@link DeviceDataDTO }>>
     */
    private Pair<DeviceDataDTO, List<DeviceDataDTO>> parseData(long time, Pointer ir, Pointer red, Pointer gsr, Pointer skinR, Pointer skinC, Pointer resp, Pointer move, Pointer updatedSkinC) {
        List<DeviceDataDTO> dataPOList = new ArrayList<>(10);
        for (int offset = 0; offset < 160; offset += 8) {
            // 500
            double irValue = ir.getDouble(offset);
            double redValue = red.getDouble(offset);

            Double skinCondValue = null;
            Double skinRValue = null;
            Double skinCValue = null;
            Double updatedSkinCValue = null;
            Double respValue = null;
            Double moveValue = null;

            if (offset <= 56) {
                // 100
                skinCondValue = gsr.getDouble(offset);
                skinRValue = skinR.getDouble(offset);
                skinCValue = skinC.getDouble(offset);
                respValue = resp.getDouble(offset);
                moveValue = move.getDouble(offset);
                updatedSkinCValue = updatedSkinC.getDouble(offset);
            }
            DeviceDataDTO d = new DeviceDataDTO(time, irValue, redValue, skinCondValue, skinRValue, skinCValue, respValue, moveValue, updatedSkinCValue);
            dataPOList.add(d);
            time = time - 2;
        }
        DeviceDataDTO first = dataPOList.get(0);
        Collections.reverse(dataPOList);
        DeviceDataDTO correctD = new DeviceDataDTO(time, first.getIr(), first.getRed(), first.getSkinCond(), first.getSkinR(), first.getSkinC(), first.getResp(), first.getMove(), first.getUpdatedSkinC());
        return Pair.of(correctD, dataPOList);
    }

    public double doProcessSkinCond(double skinCond) {
        int chunkIndex = 49;
        if (skin_index < chunkIndex) {
            SKIN_COND_LIST[skin_index++] = skinCond;
            return skinCond;
        }
        if (skin_index == chunkIndex) {
            SKIN_COND_LIST[skin_index] = skinCond;
            double[] filteredValues = realTimeFilter.process(SKIN_COND_LIST);
            return calculateMeanAbsPlusEight(filteredValues);
        }
        for (int i = 0; i < chunkIndex; i++) {
            SKIN_COND_LIST[i] = SKIN_COND_LIST[i + 1];
        }
        SKIN_COND_LIST[chunkIndex - 1] = skinCond;
        double[] filteredValues = realTimeFilter.process(SKIN_COND_LIST);
        return calculateMeanAbsPlusEight(filteredValues);
    }


    /**
     * 转为16进制字符串
     *
     * @param bytes
     * @return {@link String}
     */
    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

    /**
     * 判断是否为0
     *
     * @param num
     * @return boolean
     */
    public static boolean isFloatZero(float num) {
        return Math.abs(num) < 1e-6;
    }


    public static List<Double> readDataFromFile(String fileName) {
        List<Double> deviceDataDTOList = new ArrayList<>(100000);
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            // 一次性读取所有行
            Stream<String> lines = reader.lines();
            lines.forEach(line -> {
                deviceDataDTOList.add(Double.parseDouble(line));
            });
            return deviceDataDTOList;
        } catch (IOException e) {
            log.error("读取文件 {} 失败", fileName, e);
            throw new BizException("ERROR", "ERROR");
        }
    }

    public Integer setFilterCutOff(Double filteringParam) {
        if (SERIAL_PORT == null) {
            return 0;
        }
        if (!SERIAL_PORT.isOpen()) {
            return 0;
        }
//        USBMulAIV8Library.LIBRARY.lying_set_FilterType(filteringParam);
        return 1;
    }
}
