package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.dto.SyncAssessmentUserDTO;
import com.yunxince.intelligentsoul.entity.dto.SyncAssessmentUserDataDTO;
import com.yunxince.intelligentsoul.entity.po.SyncTableLogPO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
public interface ISyncService {


    /**
     * 同步用户数据包
     *
     * @param syncAssessmentUserDataDTO 用户表数据
     * @param file                      用户文件数据
     * @return {@link String}
     */
    String acceptSyncAssessmentUserData(SyncAssessmentUserDataDTO syncAssessmentUserDataDTO, MultipartFile file);


    /**
     * 同步组织节点数据
     *
     * @param table
     * @param data
     * @return {@link String}
     */
    String acceptSyncTableRecord(String table, String data);

    /**
     * 同步数据到上级服务器
     *
     * @param assessmentUserId
     */
    SyncAssessmentUserDTO sendSyncUserDataPackageToRemoteServer(Long assessmentUserId);


    SyncTableLogPO latestSyncLog(Long assessmentUserId);

    List<SyncAssessmentUserDTO> syncTreeUser(Long dataTreeId);
}
