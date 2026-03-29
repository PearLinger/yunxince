//package com.yunxince.intelligentsoul.file;
//
//import java.io.IOException;
//import java.nio.file.FileVisitResult;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.SimpleFileVisitor;
//import java.nio.file.StandardCopyOption;
//import java.nio.file.attribute.BasicFileAttributes;
//import java.nio.file.StandardOpenOption;
//
///**
// * @author yangyi
// * @version v 1.0
// * @date 2025/2/26 16:54
// */
//public class DirectoryCopyWithPath3 {
//
//    public static void main(String[] args) {
//        String sourcePath = "E:\\project\\yunxince";
//        String destinationPath = "D:\\test";
//        try {
//            copyDirectory(Paths.get(sourcePath), Paths.get(destinationPath));
//            System.out.println("Directory copied successfully.");
//        } catch (IOException e) {
//            System.err.println("Error copying directory: " + e.getMessage());
//        }
//    }
//
//    public static void copyDirectory(Path source, Path destination) throws IOException {
//        Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
//            @Override
//            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
//                // 创建目标目录
//                Path targetDir = destination.resolve(source.relativize(dir));
//                Files.createDirectories(targetDir);
//                return FileVisitResult.CONTINUE;
//            }
//
//            @Override
//            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
//                // 复制文件
//                Path targetFile = destination.resolve(source.relativize(file));
//                Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
//
//
//
//                return FileVisitResult.CONTINUE;
//            }
//        });
//    }
//
//    private static void saveContentAsTxt(Path sourceFile, Path targetFile) throws IOException {
//        // 获取文件名（不带后缀）
//        String fileNameWithoutExtension = removeFileExtension(targetFile.getFileName().toString());
//
//        // 构建对应的 txt 文件路径
//        Path txtFilePath = targetFile.resolveSibling(fileNameWithoutExtension + ".txt");
//
//        // 读取源文件内容
//        byte[] content = Files.readAllBytes(sourceFile);
//
//        // 将内容写入 txt 文件
//        Files.write(txtFilePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//    }
//
//    private static String removeFileExtension(String fileName) {
//        int lastIndex = fileName.lastIndexOf('.');
//        if (lastIndex != -1) {
//            return fileName.substring(0, lastIndex);
//        }
//        return fileName;
//    }
//}