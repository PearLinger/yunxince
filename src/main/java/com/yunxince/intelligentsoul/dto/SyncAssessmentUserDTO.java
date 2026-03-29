package com.yunxince.intelligentsoul.dto;


import com.yunxince.intelligentsoul.entity.po.AssessmentUserPO;
import lombok.Data;

@Data
public class SyncAssessmentUserDTO {


    private Integer success;

    private String msg;

    private String uid;

    private String url;

    private Long assessmentUserId;

    private String assessmentUserName;

    public static SyncAssessmentUserDTO fail(String msg, RemoteServerDTO remoteServerDTO, AssessmentUserPO assessmentUserPO) {
        SyncAssessmentUserDTO remoteServerSyncResultDTO = new SyncAssessmentUserDTO();
        remoteServerSyncResultDTO.setSuccess(500);
        remoteServerSyncResultDTO.setMsg(msg);
        if (remoteServerDTO != null) {
            remoteServerSyncResultDTO.setUrl(remoteServerDTO.getUrl());
            remoteServerSyncResultDTO.setUid(remoteServerDTO.getUid());
        }
        remoteServerSyncResultDTO.setAssessmentUserId(assessmentUserPO.getId());
        remoteServerSyncResultDTO.setAssessmentUserName(assessmentUserPO.getName());
        return remoteServerSyncResultDTO;
    }

    public static SyncAssessmentUserDTO fail(String msg, RemoteServerDTO remoteServerDTO, Long assessmentUserId) {
        SyncAssessmentUserDTO remoteServerSyncResultDTO = new SyncAssessmentUserDTO();
        remoteServerSyncResultDTO.setSuccess(500);
        remoteServerSyncResultDTO.setMsg(msg);
        if (remoteServerDTO != null) {
            remoteServerSyncResultDTO.setUrl(remoteServerDTO.getUrl());
            remoteServerSyncResultDTO.setUid(remoteServerDTO.getUid());
        }
        remoteServerSyncResultDTO.setAssessmentUserId(assessmentUserId);
        return remoteServerSyncResultDTO;
    }

    public static SyncAssessmentUserDTO fail(String msg, RemoteServerDTO remoteServerDTO) {
        SyncAssessmentUserDTO remoteServerSyncResultDTO = new SyncAssessmentUserDTO();
        remoteServerSyncResultDTO.setSuccess(500);
        remoteServerSyncResultDTO.setMsg(msg);
        if (remoteServerDTO != null) {
            remoteServerSyncResultDTO.setUrl(remoteServerDTO.getUrl());
            remoteServerSyncResultDTO.setUid(remoteServerDTO.getUid());
        }
        return remoteServerSyncResultDTO;
    }

    public static SyncAssessmentUserDTO success(RemoteServerDTO remoteServerDTO, AssessmentUserPO assessmentUserPO) {
        SyncAssessmentUserDTO remoteServerSyncResultDTO = new SyncAssessmentUserDTO();
        remoteServerSyncResultDTO.setSuccess(200);
        remoteServerSyncResultDTO.setMsg("同步成功");
        remoteServerSyncResultDTO.setUrl(remoteServerDTO.getUrl());
        remoteServerSyncResultDTO.setUid(remoteServerDTO.getUid());
        remoteServerSyncResultDTO.setAssessmentUserId(assessmentUserPO.getId());
        remoteServerSyncResultDTO.setAssessmentUserName(assessmentUserPO.getName());
        return remoteServerSyncResultDTO;
    }
}


