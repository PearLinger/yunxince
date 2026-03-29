package com.yunxince.intelligentsoul.common.util;

import com.yunxince.intelligentsoul.common.BizException;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;


@Slf4j
public class ZipUtil {

    /**
     * 压缩zip
     *
     * @param sourceFolderPath 源文件夹路径
     * @param zipFilePath      压缩后文件夹路径
     * @throws IOException 异常
     */
    public static void zipFolder(String sourceFolderPath, String zipFilePath) throws IOException {
        File sourceFolder = new File(sourceFolderPath);
        if (!sourceFolder.exists() || !sourceFolder.isDirectory()) {
            throw new IllegalArgumentException("Source folder does not exist or is not a directory.");
        }

        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            zipFolderContents(sourceFolder, sourceFolder.getName(), zos);
        }
    }

    /**
     * @param uploadPath       文件存储目录
     * @param dataTreeId       节点id
     * @param assessmentUserId 评估用户id
     * @return {@link String} 返回相对路径(不同操作系统分隔符不一样)
     * @throws IOException 异常
     */
    public static String zipUserDataFolder(String uploadPath, long dataTreeId, long assessmentUserId) throws IOException {
        String zipFilePath = Paths.get(uploadPath, String.valueOf(dataTreeId), assessmentUserId + ".zip").toString();
        String sourceFolderPath = Paths.get(uploadPath, String.valueOf(dataTreeId), String.valueOf(assessmentUserId)).toString();
        File sourceFolder = new File(sourceFolderPath);
        if (!sourceFolder.exists()) {
            // 创建文件夹
            Files.createDirectories(sourceFolder.toPath());
        }
        if (!sourceFolder.isDirectory()) {
            throw new IllegalArgumentException("文件夹类型错误");
        }

        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipFolderContents(sourceFolder, sourceFolder.getName(), zos);
        }
        return zipFilePath;
    }


    private static void zipFolderContents(File folder, String parentFolderName, ZipOutputStream zos) throws IOException {
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                // Recursively zip subdirectories
                String entryName = parentFolderName + "/" + file.getName() + "/";
                zos.putNextEntry(new ZipEntry(entryName));
                zos.closeEntry();
                zipFolderContents(file, entryName, zos);
            } else {
                // Zip files
                String entryName = parentFolderName + "/" + file.getName();
                zos.putNextEntry(new ZipEntry(entryName));
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                }
                zos.closeEntry();
            }
        }
    }


    /**
     * 解压用户数据
     *
     * @param inputStream      文件输入流
     * @param dataTreeId       组织id
     * @param assessmentUserId 用户id
     */
    public static void unzipUserDataFolder(InputStream inputStream, String uploadPath, long dataTreeId, long assessmentUserId) {
        String dataTreeIdStr = String.valueOf(dataTreeId);
        Path uploadDir = Paths.get(uploadPath, dataTreeIdStr, String.valueOf(assessmentUserId));
        Path uploadParentDir = Paths.get(uploadPath, dataTreeIdStr);
        // 检查是否存在同名文件夹，如果存在则重命名为原名称_bak文件夹
        Path backupDir = null;
        try {
            if (Files.exists(uploadDir)) {
                backupDir = Paths.get(uploadPath, dataTreeIdStr, assessmentUserId + "_bak");
                Files.move(uploadDir, backupDir, StandardCopyOption.REPLACE_EXISTING);
            }
            // 创建目标目录
            Files.createDirectories(uploadParentDir);
            // 解压zip文件
            try (ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {
                ZipEntry entry;
                while ((entry = zipInputStream.getNextEntry()) != null) {
                    Path entryPath = uploadParentDir.resolve(entry.getName());
                    if (entry.isDirectory()) {
                        Files.createDirectories(entryPath);
                    } else {
                        // 确保父目录存在
                        Path parent = entryPath.getParent();
                        if (parent != null) {
                            Files.createDirectories(parent);
                        }
                        Files.copy(zipInputStream, entryPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                    zipInputStream.closeEntry();
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            // 如果没有异常，删除_bak文件夹
            if (backupDir != null && Files.exists(backupDir)) {
                Files.delete(backupDir);
            }
        } catch (IOException e) {
            // 回滚bak 文件
            if (backupDir != null && Files.exists(backupDir)) {
                try {
                    Files.move(backupDir, uploadDir, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ex) {
                    log.error("备份文件回滚失败", ex);
                    throw new BizException("ERROR", "文件解压失败,回滚失败");
                }
            }
            log.error("文件解压失败", e);
            throw new BizException("ERROR", "文件解压失败");
        }
    }


    /**
     * 解压zip
     *
     * @param zipFilePath   zip文件路径
     * @param destDirectory 解压目标目录
     * @throws IOException 异常
     */
    public static void unzipFolder(String zipFilePath, String destDirectory) throws IOException {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) {
            destDir.mkdir();
        }

        try (ZipInputStream zipIn = new ZipInputStream(Files.newInputStream(Paths.get(zipFilePath)))) {
            ZipEntry entry = zipIn.getNextEntry();
            while (entry != null) {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    // 如果是文件，创建父目录（如果不存在）并解压文件
                    new File(filePath).getParentFile().mkdirs();
                    extractFile(zipIn, filePath);
                } else {
                    // 如果是目录，创建目录
                    new File(filePath).mkdirs();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }


    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = zipIn.read(buffer)) > 0) {
                fos.write(buffer, 0, len);
            }
        }
    }

}
