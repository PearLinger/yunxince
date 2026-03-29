package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.ConfigAddServerDTO;
import com.yunxince.intelligentsoul.entity.po.ConfigPO;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import com.yunxince.intelligentsoul.service.IConfigService;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import javax.annotation.Resource;
import java.util.List;

import static com.yunxince.intelligentsoul.common.R.success;

/**
 *  系统设置
 *
 * @author tsq
 * @since 2025-01-04
 */
@RestController
@RequestMapping("/v1/intelligentsoul/config")
public class ConfigController {


    @Resource
    private IConfigService configService;


    /**
     * 题库模板列表
     *
     * @return {@link R}<{@link List}<{@link QuestionTemplatePO}>>
     */
    @GetMapping("/list")
    public R<List<ConfigPO>> listConfig() {
        return success(configService.listConfig());
    }



    /**
     * 添加数据同步服务器地址
     */
    @PostMapping("/addServerUrl")
    public R<Boolean> addServerUrl(@RequestBody ConfigAddServerDTO dto) {
        return success(configService.addServerUrl(dto));
    }


    /**
     * 获取数据同步服务器地址
     */
    @GetMapping("/getServerUrl")
    public R<ConfigPO> getServerUrl() {
        return success(configService.getServerUrl());
    }

}
