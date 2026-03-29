package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.dto.FileUploadDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;

public interface FileService {
    /**
     * 上传文件接口
     *
     * @param file             上传的文件
     * @param dataTreeId        案件id
     * @param assessmentUserId 测评用户id
     * @return {@link R}<{@link String}>
     */
    R<String> upload(MultipartFile file, String dataTreeId, String assessmentUserId, String type);


    /**
     * 上传文件接口
     *
     * @param file             上传的文件
     * @param dataTreeId        案件id
     * @param assessmentUserId 测评用户id
     * @return {@link R}<{@link String}>
     */
    FileUploadDTO uploadFile(MultipartFile file,String dataTreeId,String assessmentUserId,String type);


    /**
     * 删除文件接口
     *
     * @param relativePath 相对路径
     * @return {@link R}<{@link String}>
     */
    R<String> remove(String relativePath);


    /**
     * 下载文件
     *
     * @param relativePath 相对路径
     * @param response     response
     */
    void download(String relativePath, HttpServletResponse response);


    R<String> uploadFileByByte(byte[] fileBytes,String path,String fileName);

    /**
     * 获取文件
     * @param relativePath
     * @return
     */
    File getFile(String relativePath);
}
