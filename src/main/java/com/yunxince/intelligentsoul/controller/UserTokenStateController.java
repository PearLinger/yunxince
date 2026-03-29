//package com.yunxince.intelligentsoul.controller;
//
//import com.yunxince.intelligentsoul.common.PageDTO;
//import com.yunxince.intelligentsoul.common.R;
//import com.yunxince.intelligentsoul.dto.UserTokenStateDTO;
//import com.yunxince.intelligentsoul.query.UserTokenStateQuery;
//import com.yunxince.intelligentsoul.service.UserTokenStateService;
//import com.yunxince.intelligentsoul.vo.UserTokenStateVO;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//
///**
// * token管理
// *
// * @author yangyi
// * @since 2025-01-11
// */
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/v1/intelligentsoul/user/token/state")
//public class UserTokenStateController {
//
//    private final UserTokenStateService userTokenStateService;
//
//    /**
//     * 查询分页数据
//     */
//    @PostMapping(value = "/queryPage")
//    public R<PageDTO<UserTokenStateVO>> queryPage(@RequestBody PageDTO<UserTokenStateQuery> pageDTO) {
//        PageDTO<UserTokenStateVO> page = userTokenStateService.queryPage(pageDTO);
//        return R.success(page);
//    }
//
//    /**
//     * 根据userTokenStateId查询
//     */
//    @PostMapping(value = "/getById")
//    public R<UserTokenStateVO> getById(@RequestParam Long id) {
//        UserTokenStateVO result = userTokenStateService.getById(id);
//        return R.success(result);
//    }
//
//    /**
//     * 新增
//     */
//    @PostMapping(value = "/add")
//    public R<Boolean> add(@RequestBody UserTokenStateDTO dto) {
//        return R.success(userTokenStateService.add(dto));
//    }
//
//    /**
//     * 修改
//     */
//    @PostMapping(value = "/updateById")
//    public R<Boolean> updateById(@RequestBody UserTokenStateDTO dto) {
//        return R.success(userTokenStateService.updateById(dto));
//    }
//
//    /**
//     * 删除
//     */
//    @PostMapping(value = "/removeById")
//    public R<Boolean> removeById(@RequestParam Long id) {
//        return R.success(userTokenStateService.removeById(id));
//    }
//
//
//}
