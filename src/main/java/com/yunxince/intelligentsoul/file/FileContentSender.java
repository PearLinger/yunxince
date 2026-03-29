//package com.yunxince.intelligentsoul.file;
//
///**
// * @author yangyi
// * @version v 1.0
// * @date 2025/2/26 23:39
// */
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Base64;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//import okhttp3.*;
//
//public class FileContentSender {
//    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
//    private static final OkHttpClient client = new OkHttpClient();
//
//    public static void main(String[] args) {
//        String sourcePath = "E:\\project\\yunxince";
//        String serverUrl = "http://localhost:80/copyFiles";
//        try {
//            Map<String, String> fileContents = readFilesToString(sourcePath);
//            String json = convertToJson(fileContents);
//            sendPostRequest(serverUrl, json);
//            System.out.println("Files content sent successfully.");
//        } catch (IOException e) {
//            System.err.println("Error sending files content: " + e.getMessage());
//        }
//    }
//    private static boolean isTextFile(Path file) {
//        try {
//            String contentType = Files.probeContentType(file);
//            return contentType != null && contentType.startsWith("text");
//        } catch (IOException e) {
//            return false;
//        }
//    }
//
//    private static Map<String, String> readFilesToString(String sourcePath) throws IOException {
//        Map<String, String> fileContents = new HashMap<>();
//        Path sourcePathObj = Paths.get(sourcePath);
//        try (Stream<Path> paths = Files.walk(sourcePathObj)) {
//            paths.filter(Files::isRegularFile)
//                    .forEach(file -> {
//                        try {
//                            String content;
//                            // 检查文件是否为文本文件
//                            if (isTextFile(file)) {
//                                content = Files.readString(file);
//                            } else {
//                                // 对于二进制文件，读取字节并进行 Base64 编码
//                                byte[] bytes = Files.readAllBytes(file);
//                                content = Base64.getEncoder().encodeToString(bytes);
//                            }
//                            String relativePath = sourcePathObj.relativize(file).toString();
//                            fileContents.put(relativePath, content);
//                        } catch (IOException e) {
//                            System.err.println("Error reading file: " + file + ", " + e.getMessage());
//                        }
//                    });
//        }
//        return fileContents;
//    }
//
//    private static String convertToJson(Map<String, String> fileContents) {
//        StringBuilder jsonBuilder = new StringBuilder("{");
//        boolean first = true;
//        for (Map.Entry<String, String> entry : fileContents.entrySet()) {
//            if (!first) {
//                jsonBuilder.append(",");
//            }
//            jsonBuilder.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue().replace("\"", "\\\"")).append("\"");
//            first = false;
//        }
//        jsonBuilder.append("}");
//        return jsonBuilder.toString();
//    }
//
//    private static void sendPostRequest(String url, String json) throws IOException {
//        // 使用 RequestBody.create 方法创建请求体
//        RequestBody body = RequestBody.create(json, JSON);
//        Request request = new Request.Builder()
//                .url(url)
//                .post(body)
//                .build();
//        try (Response response = client.newCall(request).execute()) {
//            if (!response.isSuccessful()) {
//                throw new IOException("Unexpected code " + response);
//            }
//        }
//    }
//
//}