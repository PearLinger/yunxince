package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterAgreeDTO;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterDTO;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterReqDTO;
import com.yunxince.intelligentsoul.dto.UpperComputerRegisterRequestDTO;
import com.yunxince.intelligentsoul.query.UpperComputerRegisterQuery;
import com.yunxince.intelligentsoul.service.UpperComputerRegisterService;
import com.yunxince.intelligentsoul.vo.UpperComputerRegisterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;


/**
 * 上位机注册
 *
 * @author yangyi
 * @since 2025-01-11
 */
@RestController
@RequestMapping("/v1/intelligentsoul/upper/computer/register")
public class UpperComputerRegisterController {
    @Resource
    UpperComputerRegisterService upperComputerRegisterService;

    /**
     * 查询分页数据
     */
    @PostMapping(value = "/queryPage")
    public R<PageDTO<UpperComputerRegisterVO>> queryPage(@RequestBody PageDTO<UpperComputerRegisterQuery> pageDTO) {
        PageDTO<UpperComputerRegisterVO> page = upperComputerRegisterService.queryPage(pageDTO);
        return R.success(page);
    }

    /**
     * 根据upperComputerRegisterId查询
     */
    @PostMapping(value = "/getById")
    public R<UpperComputerRegisterVO> getById(@RequestParam Long id) {
        UpperComputerRegisterVO result = upperComputerRegisterService.getById(id);
        return R.success(result);
    }

    /**
     * 注册上位机
     */
    @PostMapping(value = "/request")
    public R<Boolean> request(@RequestBody @Validated UpperComputerRegisterRequestDTO dto,HttpServletRequest request) {
        return R.success(upperComputerRegisterService.request(dto,request));
    }

    /**
     * 同意接受数据接口
     */
    @PostMapping(value = "/agree")
    public R<Boolean> agree(@RequestBody @Validated UpperComputerRegisterAgreeDTO dto,HttpServletRequest request) {
        return R.success(upperComputerRegisterService.updateAgree(dto));
    }

    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody UpperComputerRegisterDTO dto) {
        return R.success(upperComputerRegisterService.updateById(dto));
    }

    /**
     * 删除
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(upperComputerRegisterService.removeById(id));
    }


    /**
     * 修改设备名称
     */
    @PostMapping(value = "/updateName")
    public R<Boolean> updateName(@RequestBody @Validated UpperComputerRegisterReqDTO dto) {
        return R.success(upperComputerRegisterService.updateName(dto));
    }

}
