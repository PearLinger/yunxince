package com.yunxince.intelligentsoul.vo;

import lombok.Data;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/4 21:48
 */
@Data
public class QuestionTextTransferMp3VO {
    /**
     * 下载地址
     */
    private String downloadPath;
    /**
     * 文件名称
     */
    private String fileName;

    private Integer mp3Duration;
}
