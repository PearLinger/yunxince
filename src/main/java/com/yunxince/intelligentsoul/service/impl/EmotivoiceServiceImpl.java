package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunxince.intelligentsoul.common.BizException;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.QuestionVoiceDTO;
import com.yunxince.intelligentsoul.entity.po.QuestionPO;
import com.yunxince.intelligentsoul.entity.po.QuestionTemplatePO;
import com.yunxince.intelligentsoul.event.FileDeleteEventPublisher;
import com.yunxince.intelligentsoul.service.IQuestionService;
import com.yunxince.intelligentsoul.service.IQuestionTemplateService;
import com.yunxince.intelligentsoul.utils.Mp3DurationUtil;
import com.yunxince.intelligentsoul.vo.QuestionTextTransferMp3VO;
import com.yunxince.intelligentsoul.service.EmotivoiceService;
import com.yunxince.intelligentsoul.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/3/22 10:17
 */
@Service
@Slf4j
public class EmotivoiceServiceImpl implements EmotivoiceService {
    @Resource
    RestTemplate restTemplate;

    @Resource
    FileService fileService;

    @Resource
    IQuestionService questionService;

    @Resource
    FileDeleteEventPublisher fileDeleteEventPublisher;

    @Resource
    @Lazy
    IQuestionTemplateService questionTemplateService;

    @Override
    public QuestionTextTransferMp3VO getTextTransferMp3(QuestionVoiceDTO dto) {
        if (dto == null) {
            throw new BizException("参数异常","参数异常");
        }
        if (dto.getQuestionTemplateId() == null) {
            throw new BizException("questionTemplateId不能为空","questionTemplateId不能为空");
        }
        String text = dto.getText();
        Long questionId = dto.getQuestionId();
        if (dto == null || StrUtil.isBlank(text) || questionId == null) {
            return null;
        }
        QuestionPO byId = questionService.getById(questionId);
        String announcer = dto.getAnnouncer();
        Long questionTemplateId = dto.getQuestionTemplateId();
        QuestionTemplatePO questionTemplate = questionTemplateService.getQuestionTemplate(questionTemplateId);
        if (questionTemplate == null) {
            log.warn("问题模板未查找到:{}",questionTemplateId);
            throw new BizException("问题模板未查找到","问题模板未查找到");
        }
        String announcerValue = questionTemplate.getAnnouncer();

        QuestionTextTransferMp3VO ret = new QuestionTextTransferMp3VO();

        if (byId != null) {
            if ((announcer == null || (announcer !=null && announcer.equals(announcerValue)))
                    && text.equals(byId.getQuestion()) && StrUtil.isNotBlank(byId.getVoicePath())) {
                ret.setDownloadPath(byId.getVoicePath());
                ret.setMp3Duration(byId.getMp3Duration() == null ? null : Integer.parseInt(byId.getMp3Duration()));
                ret.setFileName(text + ".mp3");
                return ret;
            }
        }



        ResponseEntity<byte[]> response = getMp3File(text,announcer);
        //System.out.println("请求耗时：" + (System.currentTimeMillis() - l) + "ms");
        if (response.getStatusCode() == HttpStatus.OK) {
            byte[] audioData = response.getBody();


            //String voicePath = byId.getVoicePath();
            //if (StrUtil.isNotBlank(voicePath)) {
            //    fileDeleteEventPublisher.publishFileDeleteEvent(voicePath);
            //}
            String downloadPath = fileService.uploadFileByByte(audioData,"yunxinceMp3",questionId + "" + ".mp3").getData();
            ret.setFileName(text + ".mp3");
            ret.setDownloadPath(downloadPath);
            Integer mp3Duration = Mp3DurationUtil.getMp3Duration(fileService.getFile(downloadPath));
            ret.setMp3Duration(mp3Duration);
            if (byId != null) {
                questionService.update(Wrappers.<QuestionPO>lambdaUpdate().set(QuestionPO::getVoicePath,downloadPath)
                        .set(QuestionPO::getMp3Duration,mp3Duration == null? null : mp3Duration+"")
                        .eq(QuestionPO::getId,questionId));
            }

            return ret;
        } else {
            log.error("请求失败，状态码:{} ",response.getStatusCode());
            return null;
        }
    }

    @Override
    public QuestionTextTransferMp3VO getTextTransferMp3(String text,Long questionId,String announcer) {
        if (StrUtil.isBlank(text) || questionId == null) {
            return null;
        }
        QuestionPO byId = questionService.getById(questionId);
        if (byId == null) {
            log.warn("问题未查找到:{}",questionId);
            return null;
        }
        Long questionTemplateId = byId.getQuestionTemplateId();
        QuestionTemplatePO questionTemplate = questionTemplateService.getQuestionTemplate(questionTemplateId);
        if (questionTemplate == null) {
            log.warn("问题模板未查找到:{}",questionTemplateId);
            throw new BizException("问题模板未查找到","问题模板未查找到");
        }
        String announcerValue = questionTemplate.getAnnouncer();

        QuestionTextTransferMp3VO ret = new QuestionTextTransferMp3VO();
        if ((announcer == null || (announcer !=null && announcer.equals(announcerValue)))
                && text.equals(byId.getQuestion()) && StrUtil.isNotBlank(byId.getVoicePath())) {
            ret.setDownloadPath(byId.getVoicePath());
            ret.setMp3Duration(byId.getMp3Duration() == null ? null : Integer.parseInt(byId.getMp3Duration()));
            ret.setFileName(text + ".mp3");
            return ret;
        }


        ResponseEntity<byte[]> response = getMp3File(text,announcer);
        //System.out.println("请求耗时：" + (System.currentTimeMillis() - l) + "ms");
        if (response.getStatusCode() == HttpStatus.OK) {
            byte[] audioData = response.getBody();


            //String voicePath = byId.getVoicePath();
            //if (StrUtil.isNotBlank(voicePath)) {
            //    fileDeleteEventPublisher.publishFileDeleteEvent(voicePath);
            //}
            String downloadPath = fileService.uploadFileByByte(audioData,"yunxinceMp3",questionId + "" + ".mp3").getData();
            ret.setFileName(text + ".mp3");
            ret.setDownloadPath(downloadPath);
            Integer mp3Duration = Mp3DurationUtil.getMp3Duration(fileService.getFile(downloadPath));
            ret.setMp3Duration(mp3Duration);
            questionService.update(Wrappers.<QuestionPO>lambdaUpdate().set(QuestionPO::getVoicePath,downloadPath)
                            .set(QuestionPO::getMp3Duration,mp3Duration == null? null : mp3Duration+"")
                    .eq(QuestionPO::getId,questionId));

            return ret;
        } else {
            log.error("请求失败，状态码:{} ",response.getStatusCode());
            return null;
        }
    }



    private ResponseEntity<byte[]> getMp3File(String text,String announcer) {
        if (StrUtil.isBlank(announcer) || "0".equals(announcer)) {
            announcer = "1034";
        }
        // 设置请求 URL
        String url = "http://" + SystemConstants.local_address + ":8000/v1/audio/speech";

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置请求体
        String requestBody = "{\"model\": \"emoti-voice\", \"input\": \"" + text + "\", \"voice\": \""+announcer+"\", \"response_format\": \"mp3\", \"speed\": 1}";
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        // 发送 POST 请求，获取响应
        //long l = System.currentTimeMillis();

        ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.POST, entity, byte[].class);
        return response;
    }

    @Override
    public QuestionTextTransferMp3VO getTextTransferGenerateMp3(String text,Long id,String announcer) {
        if (StrUtil.isBlank(text) || id == null) {
            return null;
        }
        ResponseEntity<byte[]> response = getMp3File(text,announcer);
        QuestionTextTransferMp3VO ret = new QuestionTextTransferMp3VO();
        if (response.getStatusCode() == HttpStatus.OK) {
            byte[] audioData = response.getBody();
            String downloadPath = fileService.uploadFileByByte(audioData,"yunxinceMp3",id + "" + ".mp3").getData();
            ret.setFileName(text + ".mp3");
            ret.setDownloadPath(downloadPath);
            Integer mp3Duration = Mp3DurationUtil.getMp3Duration(fileService.getFile(downloadPath));
            ret.setMp3Duration(mp3Duration);
            return ret;
        }
        return null;
    }

    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();

        // 设置请求 URL
        String url = "http://192.168.0.106:8000/v1/audio/speech";

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置请求体
        String requestBody = "{\"model\": \"emoti-voice\", \"input\": \"" + "你好啊我是谁" + "\", \"voice\": \"1069\", \"response_format\": \"mp3\", \"speed\": 0.55}";
        System.out.println(requestBody);
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        // 发送 POST 请求，获取响应
        //long l = System.currentTimeMillis();

        ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.POST, entity, byte[].class);
    }
}
