package com.yunxince.intelligentsoul.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-02-23
*/
@Data
@Builder
@AllArgsConstructor
public class DataTreeQuery {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 名称
    */
    private String name;

    /**
    * 编码
    */
    private String code;

    /**
    * 备注
    */
    private String note;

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
    * uid
    */
    private String uid;

    /**
    * 父级id,默认为0
    */
    private Long parentId;

    /**
    * 数据树类型
    */
    private String type;

    /**
    * 级别
    */
    private Integer level;

    /**
    * 数据类型
    */
    private String dataType;

    /**
    * 路径
    */
    private String path;

    /**
    * 路径名称
    */
    private String pathName;

    /**
    * 原始id（初始和id一致）
    */
    private Integer oldId;

    /**
    * 原始uid（初始和uid一致）
    */
    private Integer oldUid;

    /**
    * IMPORT, CREATE, SYNC分别表示导入，本机创建，同步
    */
    private String source;

    /**
    * 排序字段
    */
    private Integer treeSort;


    private List<Long> parentIds;
}
