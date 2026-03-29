package com.yunxince.intelligentsoul.vo;

import lombok.Data;

import java.util.List;

/**
* <p>
* 
* </p>
*
* @author yangyi
* @since 2025-02-12
*/
@Data
public class DataTreeListVO {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
    * 名称
    */
    private String name;



    /**
    * 创建时间
    */
    private Long createTime;

    /**
    * 更新时间
    */
    private Long updateTime;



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
     * 是否在线
     */
    private Boolean online;

    private String note;


    /**
     * 排序字段
     */
    private Integer treeSort;

    /**
     * 子数据树
     */
    private List<DataTreeListVO> sonDataTrees;



}
