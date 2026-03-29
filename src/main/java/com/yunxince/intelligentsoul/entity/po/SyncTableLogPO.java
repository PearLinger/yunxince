package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;


@Data
@TableName("sync_table_log")
public class SyncTableLogPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 同步表名
     */
    private String tableName;

    /**
     * 上次同步数据更新时间
     */
    private Long syncUpdateTime;

    /**
     * 远程服务器uid
     */
    private String remoteServerUid;

    /**
     * 同步数据主键id
     */
    private Long dataId;

    /**
     * 同步状态
     */
    private Boolean status;

    /**
     * 失败理由
     */
    private String reason;

    /**
     * 创建时间
     */
    private Long createTime;
}
