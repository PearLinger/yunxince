//package com.yunxince.intelligentsoul.controller;
//
//import com.yunxince.intelligentsoul.common.PageDTO;
//import com.yunxince.intelligentsoul.common.R;
//import com.yunxince.intelligentsoul.dto.AssessmentFileDTO;
//import com.yunxince.intelligentsoul.dto.AssessmentVideoDTO;
//import com.yunxince.intelligentsoul.entity.AssessmentVideo;
//import com.yunxince.intelligentsoul.query.AssessmentFileQuery;
//import com.yunxince.intelligentsoul.query.AssessmentVideoQuery;
//import com.yunxince.intelligentsoul.service.AssessmentFileService;
//import com.yunxince.intelligentsoul.service.AssessmentVideoService;
//import com.yunxince.intelligentsoul.vo.AssessmentFileVO;
//import com.yunxince.intelligentsoul.vo.AssessmentVideoVO;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import javax.annotation.Resource;
//
///**
// * 视频管理
// *
// * @author tsq
// * @since 2025-01-04
// */
//@Controller
//@RequestMapping("/v1/intelligentsoul/assessment-video")
//public class AssessmentVideoController {
//    @Resource
//    AssessmentVideoService assessmentVideoService;
//    /**
//     * 查询分页数据
//     */
//    @PostMapping(value = "/queryPage")
//    public R<PageDTO<AssessmentVideoVO>> queryPage(@RequestBody PageDTO<AssessmentVideoQuery> pageDTO) {
//        PageDTO<AssessmentVideoVO> page = assessmentVideoService.queryPage(pageDTO);
//        return R.success(page);
//    }
//
//    /**
//     * 根据主键id查询
//     */
//    @PostMapping(value = "/getById")
//    public R<AssessmentVideoVO> getById(@RequestParam Long id) {
//        AssessmentVideoVO result = assessmentVideoService.getById(id);
//        return R.success(result);
//    }
//
//    /**
//     * 新增
//     */
//    @PostMapping(value = "/add")
//    public R<Boolean> add(@RequestBody AssessmentVideoDTO dto) {
//        return R.success(assessmentVideoService.add(dto));
//    }
//
//    /**
//     * 修改
//     */
//    @PostMapping(value = "/updateById")
//    public R<Boolean> updateById(@RequestBody AssessmentVideoDTO dto) {
//        return R.success(assessmentVideoService.updateById(dto));
//    }
//
//    /**
//     * 删除
//     */
//    @PostMapping(value = "/removeById")
//    public R<Boolean> removeById(@RequestParam Long id) {
//        return R.success(assessmentVideoService.removeById(id));
//    }
//}
