package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.service.FileService;
import com.yunxince.intelligentsoul.service.SensevoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.*;
import java.util.Collections;
import java.util.Enumeration;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/3/22 11:34
 */
@Service
@Slf4j
public class SensevoiceServiceImpl implements SensevoiceService {
    @Resource
    RestTemplate restTemplate;

    @Override
    public String getVoiceTransferText(String path) {
        if (StrUtil.isEmpty(path)) {
            return null;
        }
        try {
            // 设置请求 URL
            String url = "http://" + SystemConstants.local_address + ":8080/api/v1/asr";

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_FORM_URLENCODED));
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            // 占位符 IP 地址、端口和路径
            String port = "80";

            // 定义带有占位符的请求体模板
            String requestBodyTemplate = "url=http://%s:%s/download?relativePath=%s";

            // 使用 String.format 替换占位符
            String requestBody = String.format(requestBodyTemplate,SystemConstants.internet_ip,port,path);

            HttpEntity<String> entity = new HttpEntity<>(requestBody,headers);

            // 发送 POST 请求
            ResponseEntity<String> response = restTemplate.exchange(url,HttpMethod.POST,entity,String.class);

            // 输出响应结果
            JSONObject jsonObject = new JSONObject(response.getBody());
            log.info("mp3转文字结果:{}",jsonObject);
            return jsonObject.getStr("text");
        } catch (Exception e) {
            log.error("转换失败",e);
            return null;
        }
    }



        public static void main(String[] args) throws UnknownHostException {
            SensevoiceServiceImpl sensevoiceService = new SensevoiceServiceImpl();
            String voiceTransferText = sensevoiceService.getVoiceTransferText("1/avatar/1.m4a");
            System.out.println(voiceTransferText);
        }
}
