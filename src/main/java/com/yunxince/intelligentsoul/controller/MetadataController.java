package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.MetadataDTO;
import com.yunxince.intelligentsoul.query.MetadataQuery;
import com.yunxince.intelligentsoul.service.MetadataService;
import com.yunxince.intelligentsoul.vo.MetadataVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 元数据管理
 *
 * @author yangyi
 * @since 2025-01-12
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/metadata")
public class MetadataController {

    private final MetadataService metadataService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<MetadataVO>> queryPage(@RequestBody PageDTO<MetadataQuery> pageDTO) {
        PageDTO<MetadataVO> page = metadataService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据metadataId查询
     */
    @PostMapping(value = "/getById")
    public R<MetadataVO> getById(@RequestParam Long id) {
        MetadataVO result = metadataService.getById(id);
        return R.success(result);
    }

    /**
     * 新增
     */
    @PostMapping(value = "/add")
    public R<Boolean> add(@RequestBody MetadataDTO dto) {
        return R.success(metadataService.add(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody MetadataDTO dto) {
        return R.success(metadataService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(metadataService.removeById(id));
    }


}
