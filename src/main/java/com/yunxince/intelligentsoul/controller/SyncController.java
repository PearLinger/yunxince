package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.entity.dto.SyncAssessmentUserDataDTO;
import com.yunxince.intelligentsoul.service.ISyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 * 同步上位机数据
 *
 * @author tsq
 * @since 2025-01-04
 */
@Slf4j
@RestController
@RequestMapping("/v1/intelligentsoul/sync")
public class SyncController {


    @Resource
    private ISyncService syncService;

    /**
     * @param syncAssessmentUserDataDTO 数据库数据
     * @param file                      文件数据
     * @return {@link R}<{@link String}>
     */
    @PostMapping("/user-data")
    public R<String> syncAssessmentUserData(@RequestPart("syncAssessmentUserData") SyncAssessmentUserDataDTO syncAssessmentUserDataDTO, @RequestPart("file") MultipartFile file) {
        return success(syncService.acceptSyncAssessmentUserData(syncAssessmentUserDataDTO, file));
    }

    /**
     * 注意，我们使用的是 @RequestPart 注解，而不是 @RequestParam。spring 会根据 multipart 请求中每个 part 的 content-type 来选择 HttpMessageConverter 对参数进行封装。
     * 也就说，使用 @RequestPart 会自动把 multipart 请求中的 JSON 参数封装为 Java 对象。
     *
     * @param table 同步表
     * @param data  同步PO数据
     * @return {@link R}<{@link Integer}>
     */
    @PostMapping("/table")
    public R<String> syncData(@RequestParam("table") String table, @RequestBody String data) {
        return success(syncService.acceptSyncTableRecord( table, data));
    }

}
