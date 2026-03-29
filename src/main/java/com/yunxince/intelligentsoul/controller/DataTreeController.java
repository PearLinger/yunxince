package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.DataTreeAddDTO;
import com.yunxince.intelligentsoul.dto.DataTreeUpdateDTO;
import com.yunxince.intelligentsoul.query.DataTreeQuery;
import com.yunxince.intelligentsoul.service.DataTreeService;
import com.yunxince.intelligentsoul.vo.DataTreeListVO;
import com.yunxince.intelligentsoul.vo.DataTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
* 项目树接口
*
*
*
* @author yangyi
* @since 2025-02-12
*/
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/data/tree")
public class DataTreeController {

    private final DataTreeService dataTreeService;
    /**
     * 树拖动(上位机节点-upper_computer不支持,不允许不同层级拖动)
     * currentNodeId 拖动的节点主键id
     * previousNodeId 上一个节点的主键id(上一个节点为空则不传)
     */
    @PostMapping(value = "/treeDrag")
    public R<Boolean> treeDrag(@RequestParam Long currentNodeId,@RequestParam(required = false) Long previousNodeId) {
        return R.success(dataTreeService.treeDrag(currentNodeId,previousNodeId));
    }


    /**
     * 查询数据树
     */
    @GetMapping(value = "/list")
    public R<List<DataTreeListVO>> list() {
        List<DataTreeListVO> dataTreeListVOS = dataTreeService.queryListDataTreeByTree();
        return R.success(dataTreeListVOS);
    }
    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<DataTreeVO>> queryPage(@RequestBody PageDTO<DataTreeQuery> pageDTO) {
        PageDTO<DataTreeVO> page = dataTreeService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据主键id查询
     */
    @GetMapping(value = "/getById")
    public R<DataTreeVO> getById(@RequestParam Long id) {
        DataTreeVO result = dataTreeService.getDataTreeVoById(id);
        return R.success(result);
    }

    /**
     * 新增树节点
     */
    @PostMapping(value = "/add")
    public R<Long> add(@RequestBody @Validated DataTreeAddDTO dto) {
        return R.success(dataTreeService.addDataTree(dto,null));
    }

    /**
     * 修改树节点名称
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody @Validated DataTreeUpdateDTO dto) {
        return R.success(dataTreeService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(dataTreeService.removeById(id));
    }


}
