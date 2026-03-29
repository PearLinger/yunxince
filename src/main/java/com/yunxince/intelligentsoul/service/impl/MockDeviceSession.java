package com.yunxince.intelligentsoul.service.impl;

import com.yunxince.intelligentsoul.common.DeviceStateEnum;
import com.yunxince.intelligentsoul.common.util.FileUtil;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;
import com.yunxince.intelligentsoul.ws.MyWebSocket;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.yunxince.intelligentsoul.common.DeviceStateEnum.DEVICE_NO_CONN;
import static com.yunxince.intelligentsoul.common.DeviceStateEnum.OPEN_OK;
import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.GRAPH_DATA_TYPE;
import static com.yunxince.intelligentsoul.constants.DeviceDataConstant.ORIGINAL_DATA_TYPE;

@Slf4j
public class MockDeviceSession {

    private static final long PUSH_INTERVAL_MS = 40L;

    private final long assessmentGraphRecordId;

    private final MyWebSocket myWebSocket;

    private final String graphDataFileName;

    private final String originalDataFileName;

    private final List<DeviceDataDTO> graphSourceData;

    private final List<DeviceDataDTO> originalSourceData;

    private volatile boolean running;

    private Thread workerThread;

    public MockDeviceSession(long assessmentGraphRecordId, long sourceRecordId, String uploadPath, MyWebSocket myWebSocket) {
        this.assessmentGraphRecordId = assessmentGraphRecordId;
        this.myWebSocket = myWebSocket;
        this.graphDataFileName = FileUtil.getFileName(uploadPath, assessmentGraphRecordId, GRAPH_DATA_TYPE);
        this.originalDataFileName = FileUtil.getFileName(uploadPath, assessmentGraphRecordId, ORIGINAL_DATA_TYPE);
        this.graphSourceData = new ArrayList<>(FileUtil.readDataFromFile(FileUtil.getFileName(uploadPath, sourceRecordId, GRAPH_DATA_TYPE)));

        String originalSourceFile = FileUtil.getFileName(uploadPath, sourceRecordId, ORIGINAL_DATA_TYPE);
        if (Files.exists(Paths.get(originalSourceFile))) {
            this.originalSourceData = new ArrayList<>(FileUtil.readDataFromFile(originalSourceFile));
        } else {
            this.originalSourceData = new ArrayList<>(this.graphSourceData);
        }
    }

    public synchronized Integer openDevice() {
        ensureFileExists(graphDataFileName);
        ensureFileExists(originalDataFileName);
        running = true;
        workerThread = new Thread(this::streamLoop, "mock-device-session-" + assessmentGraphRecordId);
        workerThread.setDaemon(true);
        workerThread.start();
        return 1;
    }

    public synchronized Integer closeDevice() {
        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
            workerThread = null;
        }
        return 1;
    }

    public DeviceStateEnum getDeviceState() {
        return running ? OPEN_OK : DEVICE_NO_CONN;
    }

    public Integer setFilterCutOff(Double filteringParam) {
        return 1;
    }

    public long getAssessmentGraphRecordId() {
        return assessmentGraphRecordId;
    }

    private void streamLoop() {
        if (graphSourceData.isEmpty()) {
            log.warn("Mock device source data is empty, assessmentGraphRecordId={}", assessmentGraphRecordId);
            return;
        }
        int graphIndex = 0;
        int originalIndex = 0;
        while (running) {
            try {
                DeviceDataDTO sourceData = graphSourceData.get(graphIndex);
                DeviceDataDTO graphData = copyWithCurrentTime(sourceData, System.currentTimeMillis());
                myWebSocket.sendToView(assessmentGraphRecordId, JsonUtils.toJson(Collections.singleton(graphData)));
                FileUtil.appendDataToFile(com.yunxince.intelligentsoul.common.util.SerialCommonUtil.IS_START, graphDataFileName, Collections.singletonList(graphData));

                List<DeviceDataDTO> originalBatch = new ArrayList<>();
                int batchSize = Math.min(10, originalSourceData.size());
                long batchStartTime = System.currentTimeMillis();
                for (int i = 0; i < batchSize; i++) {
                    DeviceDataDTO originalData = copyWithCurrentTime(originalSourceData.get(originalIndex), batchStartTime - (batchSize - i - 1) * 2L);
                    originalBatch.add(originalData);
                    originalIndex = (originalIndex + 1) % originalSourceData.size();
                }
                FileUtil.appendDataToFile(com.yunxince.intelligentsoul.common.util.SerialCommonUtil.IS_START, originalDataFileName, originalBatch);

                graphIndex = (graphIndex + 1) % graphSourceData.size();
                Thread.sleep(PUSH_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.error("Mock device stream failed, assessmentGraphRecordId={}", assessmentGraphRecordId, e);
            }
        }
    }

    private DeviceDataDTO copyWithCurrentTime(DeviceDataDTO sourceData, long time) {
        return new DeviceDataDTO(
                time,
                sourceData.getIr(),
                sourceData.getRed(),
                sourceData.getSkinCond(),
                sourceData.getSkinR(),
                sourceData.getSkinC(),
                sourceData.getResp(),
                sourceData.getMove(),
                sourceData.getUpdatedSkinC()
        );
    }

    private void ensureFileExists(String pathFile) {
        Path path = Paths.get(pathFile);
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create mock device file: " + pathFile, e);
        }
    }
}
