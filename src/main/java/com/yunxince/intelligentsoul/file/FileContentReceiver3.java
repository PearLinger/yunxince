//package com.yunxince.intelligentsoul.file;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Base64;
//import java.util.Map;
//
//@RestController
//public class FileContentReceiver3 {
//    private static final String DESTINATION_PATH = "D:\\test1";
//
//
//
//    @PostMapping("/copyFiles")
//    public ResponseEntity<String> copyFiles(@RequestBody Map<String, String> fileContent) {
//        try {
//            for (Map.Entry<String, String> entry : fileContent.entrySet()) {
//                String relativePath = entry.getKey();
//                String content = entry.getValue();
//                Path targetPath = Paths.get(DESTINATION_PATH, relativePath);
//                Files.createDirectories(targetPath.getParent());
//                if (isBase64Encoded(content)) {
//                    byte[] bytes = Base64.getDecoder().decode(content);
//                    Files.write(targetPath, bytes);
//                } else {
//                    Files.writeString(targetPath, content);
//                }
//            }
//            return new ResponseEntity<>("Files copied successfully.", HttpStatus.OK);
//        } catch (IOException e) {
//            return new ResponseEntity<>("Error copying files: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//
//    private static boolean isBase64Encoded(String content) {
//        try {
//            Base64.getDecoder().decode(content);
//            return true;
//        } catch (IllegalArgumentException e) {
//            return false;
//        }
//    }
//}