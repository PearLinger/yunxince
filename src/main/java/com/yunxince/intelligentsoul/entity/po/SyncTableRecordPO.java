package com.yunxince.intelligentsoul.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 *
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Data
@TableName("sync_table_record")
public class SyncTableRecordPO implements Serializable {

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
    private Long lastSyncUpdateTime;

    /**
     * 远程服务器uid
     */
    private String remoteServerUid;


    /**
     * 同步数据主键id
     */
    private Long dataId;
}
