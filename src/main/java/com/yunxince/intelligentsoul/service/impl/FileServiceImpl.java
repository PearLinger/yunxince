package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.StrUtil;
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.common.util.StringUtil;
import com.yunxince.intelligentsoul.dto.FileUploadDTO;
import com.yunxince.intelligentsoul.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;


@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.path}")
    private String uploadPath = "tmp/yunxince/data";

    @Override
    public R<String> upload(MultipartFile file,String dataTreeId,String assessmentUserId,String type) {
        // 检查文件是否为空
        if (!StringUtil.isOkFileTypeFolder(type)) {
            return R.error("文件分类只能为小写字母");
        }
        if (file.isEmpty()) {
            return R.error("文件为空");
        }
        // 检查文件名是否包含非法字符
        if (StringUtil.containsIllegalCharacters(file.getOriginalFilename())) {
            return R.error("文件名称包含非法字符: \\/:*?\"<>|");
        }
        Path uploadDir;
        if (dataTreeId == null) {
            dataTreeId = "";
        }
        if (StringUtils.hasText(type)) {
            // 可以根据系统构建不同的目录结构, 即使在win环境下传入 a/b , c/d , e\f --> 最终会构建为 a/b/c/d/e/f
            uploadDir = Paths.get(uploadPath,dataTreeId,assessmentUserId,type);
        } else {
            uploadDir = Paths.get(uploadPath,dataTreeId,assessmentUserId);
        }

        try {
            Files.createDirectories(uploadDir);
            // 构建目标文件路径
            Path filePath = uploadDir.resolve(file.getOriginalFilename());
            // 保存文件
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
            // 返回文件的相对路径
            String relativePath;
            if (StringUtils.hasText(type)) {
                relativePath = Paths.get(dataTreeId,assessmentUserId,type,file.getOriginalFilename()).toString();
            } else {
                relativePath = Paths.get(dataTreeId,assessmentUserId,file.getOriginalFilename()).toString();
            }

            // 统一返回linux风格路径
            return R.success(StringUtil.normalizePath(relativePath));
        } catch (IOException e) {
            log.error("[文件] 上传失败",e);
            return R.error("文件上传失败, 请联系管理员");
        }
    }


    @Override
    public R<String> remove(String relativePath) {
        // 构建文件路径
        Path filePath = Paths.get(uploadPath,relativePath);
        // 检查文件是否存在
        if (!Files.exists(filePath)) {
            return R.error("文件不存在");
        }
        try {
            // 删除文件
            Files.delete(filePath);
            return R.success("文件删除成功");
        } catch (IOException e) {
            log.error("[文件] 文件删除失败",e);
            return R.error("文件删除失败, 请联系管理员");
        }
    }


    @Override
    public void download(String relativePath,HttpServletResponse response) {
//        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
//            relativePath = relativePath.replace("\\", "/");
//        }
        Path filePath = Paths.get(uploadPath,relativePath);
        if (!Files.exists(filePath)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        // 设置响应头，确保中文名称不会乱码
        response.setHeader("Content-Disposition","attachment; filename=" + new String(filePath.getFileName().toString().getBytes(StandardCharsets.UTF_8),StandardCharsets.ISO_8859_1));
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try (InputStream inputStream = Files.newInputStream(filePath); OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer,0,bytesRead);
            }
        } catch (IOException e) {
            log.error("[文件] 文件删除失败",e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public FileUploadDTO uploadFile(MultipartFile file,String dataTreeId,String assessmentUserId,String type)
    {
        R<String> upload = upload(file,dataTreeId,assessmentUserId,type);
        FileUploadDTO fileUploadDTO = new FileUploadDTO();
        fileUploadDTO.setSize(convertBytes(file.getSize()));
        fileUploadDTO.setFilePath(upload.getData());
        fileUploadDTO.setName(file.getOriginalFilename());
        return fileUploadDTO;
    }

    @Override
    public R<String> uploadFileByByte(byte[] fileBytes,String path,String fileName) {
        if (StrUtil.isBlank(path)) {
            return R.error("文件路径为空");
        }
        if (StrUtil.isBlank(fileName)) {
            return R.error("文件名为空");
        }
        if (fileBytes == null || fileBytes.length == 0) {
            return R.error("文件为空");
        }
        Path uploadDir = Paths.get(uploadPath,path);

        try {
            Files.createDirectories(uploadDir);
            // 构建目标文件路径
            Path filePath = uploadDir.resolve(fileName);
            // 使用流的方式保存文件
            try (OutputStream outputStream = new FileOutputStream(filePath.toFile())) {
                outputStream.write(fileBytes);
            }
            String relativePath = filePath.toString();


            // 统一返回linux风格路径
            return R.success(StringUtil.normalizePath(relativePath).replace(uploadPath,""));
        } catch (IOException e) {
            log.error("[文件] 上传失败",e);
            return R.error("文件上传失败, 请联系管理员");
        }
    }

    @Override
    public File getFile(String relativePath) {
        if (StrUtil.isBlank(relativePath)) {
            return null;
        }
        Path filePath = Paths.get(uploadPath, relativePath);
        if (!Files.exists(filePath)) {
            return null;
        }
        try {
            return filePath.toFile();
        } catch (Exception e) {
            log.error("[文件] 获取文件失败", e);
            return null;
        }
    }

    public static void main(String[] args) {
        // 测试不同字节数的转换
        System.out.println(convertBytes(512));
        System.out.println(convertBytes(2028));
        System.out.println(convertBytes(1322352600L));
    }

    public static String convertBytes(long bytes) {
        DecimalFormat df = new DecimalFormat("#.00");
        if (bytes < 1024) {
            // 小于 1KB 时，直接显示字节数，不保留小数
            return bytes + "B";
        } else if (bytes < 1024 * 1024) {
            // 小于 1MB 时，显示为 KB
            return df.format((double)bytes / 1024) + "KB";
        } else if (bytes < 1024 * 1024 * 1000) {
            // 大于等于 1MB 时，显示为 MB 并保留两位小数
            return df.format((double) bytes / (1024 * 1024)) + "M";
        }else{
            return df.format((double) bytes / (1024 * 1024 * 1024)) + "G";
        }
    }
}
