//package com.yunxince.intelligentsoul.file;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.nio.file.attribute.BasicFileAttributes;
//
///**
// * @author yangyi
// * @version v 1.0
// * @date 2025/2/26 16:54
// */
//public class DirectoryCopyWithPath4 {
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
//                return FileVisitResult.CONTINUE;
//            }
//        });
//    }
//
//
//}