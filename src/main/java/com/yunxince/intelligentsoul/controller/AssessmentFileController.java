package com.yunxince.intelligentsoul.controller;

import com.yunxince.intelligentsoul.common.PageDTO;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.AssessmentFileDTO;
import com.yunxince.intelligentsoul.dto.UploadAvatarDTO;
import com.yunxince.intelligentsoul.query.AssessmentFilePageQuery;
import com.yunxince.intelligentsoul.query.AssessmentFileQuery;
import com.yunxince.intelligentsoul.service.AssessmentFileService;
import com.yunxince.intelligentsoul.vo.AssessmentFileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


/**
* 文件上传接口
*
* @author yangyi
* @since 2025-03-01
*/
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/intelligentsoul/assessment/file")
public class AssessmentFileController {

    private final AssessmentFileService assessmentFileService;


    /**
     * 新增base64头像接口
     *
     * @return {@link R}<{@link String}>
     */
    @PostMapping("/uploadAvatar")
    public R<String> uploadAvatar(@RequestBody UploadAvatarDTO uploadAvatarDTO) {
        return R.success(assessmentFileService.uploadAvatar(uploadAvatarDTO));
    }

    /**
     * 新增文件接口
     *
     * @param file             上传的文件
     * @param assessmentUserId 测评用户主键id
     * @param type             文件类型(头像传avatar,附件传file)
     * @return {@link R}<{@link String}>
     */
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file,
                            @RequestParam("assessmentUserId") Long assessmentUserId,
                            @RequestParam("type") String type) {
        return R.success(assessmentFileService.upload(file,assessmentUserId,type));
    }

    /**
     * 查询附件数据集合
     */
    @PostMapping(value = "/queryFilePage")
    public R<PageDTO<AssessmentFileVO>> queryFilePage(@RequestBody PageDTO<AssessmentFilePageQuery> pageDTO) {
        PageDTO<AssessmentFileVO> page = assessmentFileService.queryFilePage(pageDTO);
        return R.success(page);
    }

    /**
     * 删除附件
     */
    @PostMapping(value = "/removeById")
    public R<Boolean> removeById(@RequestParam Long id) {
        return R.success(assessmentFileService.removeById(id));
    }



    /**
     * 根据assessmentFileId查询
     */
    @PostMapping(value = "/getById")
    public R<AssessmentFileVO> getById(@RequestParam Long id) {
        AssessmentFileVO result = assessmentFileService.getById(id);
        return R.success(result);
    }


    /**
     * 修改
     */
    @PostMapping(value = "/updateById")
    public R<Boolean> updateById(@RequestBody AssessmentFileDTO dto) {
        return R.success(assessmentFileService.updateById(dto));
    }




}
