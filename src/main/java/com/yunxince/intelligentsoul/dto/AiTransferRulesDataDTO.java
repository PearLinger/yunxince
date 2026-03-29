package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 14:45
 */
@Data
public class AiTransferRulesDataDTO {
    /**
     * 答案
     */
    private String answer;
    /**
     * 答案mp3路径
     */
    private String answerMp3Path;

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务值
     */
    private String businessValue;

    /**
     * 关联id
     */
    private String refId;



    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 更新时间
     */
    private Long updateTime;

    /**
     * 创建用户id
     */
    private Long createUserId;

    /**
     * 更新用户id
     */
    private Long updateUserId;

    /**
     * 业务信息
     */
    private String businessNote;


    /**
     * 父id
     */
    private Long parentId;

    /**
     * 子id
     */
    private Long sonId;


    private AiTransferRulesDataDTO parent;

    private AiTransferRulesDataDTO son;

    /**
     * 排序字段
     */
    private Integer rank;

    /**
     * MP3转答案内容
     */
    private String mp3Answer;

    /**
     * 音频路径
     */
    private String mp3Path;

    /**
     * 音频时长
     */
    private String mp3Duration;


    public static AiTransferRulesDataDTO buildLinkedList(List<AiTransferRulesDataDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return null;
        }
        // 根据 rank 字段排序
        Collections.sort(dtoList, Comparator.comparingInt(AiTransferRulesDataDTO::getRank));

        for (int i = 0; i < dtoList.size(); i++) {
            AiTransferRulesDataDTO current = dtoList.get(i);
            if (i > 0) {
                AiTransferRulesDataDTO prev = dtoList.get(i - 1);
                current.setParent(prev);
                prev.setSon(current);
            }
        }
        return dtoList.get(0);
    }
}
