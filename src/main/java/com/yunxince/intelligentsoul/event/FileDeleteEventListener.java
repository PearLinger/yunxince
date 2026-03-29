package com.yunxince.intelligentsoul.event;

import cn.hutool.core.util.StrUtil;
import com.yunxince.intelligentsoul.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/4 22:39
 */
// 事件监听器类
@Component
@Slf4j
public class FileDeleteEventListener {
    @Resource
    FileService fileService;
    // 监听文件删除事件
    @EventListener
    public void handleFileDeleteEvent(FileDeleteEvent event) {
        String filePath = event.getFilePath();
        if (StrUtil.isNotBlank(filePath)) {
            try {
                fileService.remove(filePath);
            } catch (Exception e) {
                log.error("删除文件事件执行失败", e);
            }
        }
    }
}