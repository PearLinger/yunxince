//package com.yunxince.intelligentsoul.file;
//
///**
// * @author yangyi
// * @version v 1.0
// * @date 2025/2/26 23:55
// */
//import com.fasterxml.jackson.databind.ObjectMapper;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Base64;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.stream.Stream;
//import okhttp3.*;
//
//public class FileContentSender3 {
//    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
//    private static final OkHttpClient client = new OkHttpClient();
//    private static final ObjectMapper objectMapper = new ObjectMapper();
//
//    public static void main(String[] args) {
//        String sourcePath = "E:\\project\\yunxince";
//        String serverUrl = "http://localhost:80/copyFiles";
//        try {
//            sendFiles(sourcePath, serverUrl);
//            System.out.println("Files content sent successfully.");
//        } catch (IOException e) {
//            System.err.println("Error sending files content: " + e.getMessage());
//        }
//    }
//
//    private static void sendFiles(String sourcePath, String serverUrl) throws IOException {
//        Path sourcePathObj = Paths.get(sourcePath);
//        try (Stream<Path> paths = Files.walk(sourcePathObj)) {
//            paths.filter(Files::isRegularFile)
//                    .forEach(file -> {
//                        try {
//                            String content;
//                            if (isTextFile(file)) {
//                                content = Files.readString(file);
//                            } else {
//                                byte[] bytes = Files.readAllBytes(file);
//                                content = Base64.getEncoder().encodeToString(bytes);
//                            }
//                            String relativePath = sourcePathObj.relativize(file).toString();
//                            sendSingleFile(serverUrl, relativePath, content);
//                        } catch (IOException e) {
//                            System.err.println("Error reading file: " + file + ", " + e.getMessage());
//                        }
//                    });
//        }
//    }
//
//    private static void sendSingleFile(String url, String relativePath, String content) throws IOException {
//        Map<String, String> fileContent = new HashMap<>();
//        fileContent.put(relativePath, content);
//        String json = objectMapper.writeValueAsString(fileContent);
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
//    private static boolean isTextFile(Path file) {
//        try {
//            String contentType = Files.probeContentType(file);
//            return contentType != null && contentType.startsWith("text");
//        } catch (IOException e) {
//            return false;
//        }
//    }
//}