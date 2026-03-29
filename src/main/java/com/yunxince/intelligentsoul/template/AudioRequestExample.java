package com.yunxince.intelligentsoul.template;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/3/22 14:53
 */
import com.yunxince.intelligentsoul.common.R;
import com.yunxince.intelligentsoul.service.FileService;
import com.yunxince.intelligentsoul.service.impl.FileServiceImpl;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class AudioRequestExample {
    public static void openaiAudio(String text, String outPath) {
        // 创建 RestTemplate 实例
        RestTemplate restTemplate = new RestTemplate();

        // 设置请求 URL
        String url = "http://192.168.124.145:8000/v1/audio/speech";

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置请求体
        String requestBody = "{\"model\": \"emoti-voice\", \"input\": \"" + text + "\", \"voice\": \"984\", \"response_format\": \"mp3\", \"speed\": 0.65}";
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        // 发送 POST 请求，获取响应
        ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.POST, entity, byte[].class);

        if (response.getStatusCode() == HttpStatus.OK) {
            byte[] audioData = response.getBody();
            FileServiceImpl fileService = new FileServiceImpl();
            R<String> test = fileService.uploadFileByByte(audioData,"123","test.mp3");
            System.out.println(test);
            try (OutputStream outputStream = new FileOutputStream(outPath)) {
                if (audioData != null) {
                    outputStream.write(audioData);
                    System.out.println("音频文件已成功保存到: " + outPath);
                }
            } catch (IOException e) {
                System.err.println("保存音频文件时出错: " + e.getMessage());
            }
        } else {
            System.err.println("请求失败，状态码: " + response.getStatusCode());
        }
    }

    public static void main(String[] args) {
        String text = "总书记强调以高质量发展统揽全局，贵州有着丰富的资源，希望能借此东风，在产业升级上大步迈进，把资源优势真正转化为经济优势";
        String outPath = "output.mp3";
        openaiAudio(text, outPath);
    }
}