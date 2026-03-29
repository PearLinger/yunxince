package com.yunxince.intelligentsoul.utils;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/15 19:41
 */
import com.mpatric.mp3agic.Mp3File;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
public class Mp3DurationUtil {

    public static Integer getMp3Duration(File file) {
        long startTime = System.currentTimeMillis();
        Mp3File mp3File = null;
        Integer durationInSeconds = null;
        try {
            mp3File = new Mp3File(file);
            durationInSeconds = Integer.valueOf(mp3File.getLengthInSeconds()+"");
            //增加一秒钟 防止前端播放时间不足导致语音播放不全
            durationInSeconds = durationInSeconds + 1;
        } catch (Exception e) {
            log.error("获取时长时出现错误",e);
            return null;
        } finally {
            if (mp3File != null) {
                mp3File = null; // 释放引用
            }
            long endTime = System.currentTimeMillis();
            log.info("执行时间:{}", (endTime - startTime) + "ms");
        }
        if (durationInSeconds < 1) {
            durationInSeconds = 1;
        }
        return durationInSeconds;
    }

    public static void main(String[] args) {
        int mp3Duration = getMp3Duration(new File("D:\\soft\\MicrosoftVSCode\\_\\resources\\app\\out\\vs\\platform\\accessibilitySignal\\browser\\media\\warning.mp3"));
        System.out.println("总秒数: " + mp3Duration);
    }

}