package com.yunxince.intelligentsoul.controller;


import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;


@RestController
public class FileController {

    @Resource
    private FileService fileService;

    /**
     * 上传文件接口
     *
     * @param file             上传的文件
     * @param dataTreeId       组织节点id
     * @param assessmentUserId 测评用户id
     * @param type             文件夹类型(会按照type建立子文件夹)
     * @return {@link R}<{@link String}>
     */
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file,
                            @RequestParam("dataTreeId") String dataTreeId,
                            @RequestParam("assessmentUserId") String assessmentUserId,
                            @RequestParam("type") String type) {
        return fileService.upload(file, dataTreeId, assessmentUserId, type);
    }

    /**
     * 下载文件
     *
     * @param relativePath 相对路径
     * @param response     response
     */
    @GetMapping("/download")
    public void download(@RequestParam("relativePath") String relativePath, HttpServletResponse response) {
        fileService.download(relativePath, response);
    }

    /**
     * 删除文件接口
     *
     * @param relativePath 相对路径
     * @return {@link R}<{@link String}>
     */
    @DeleteMapping("/remove")
    public R<String> remove(@RequestParam("relativePath") String relativePath) {
        return fileService.remove(relativePath);
    }

}
