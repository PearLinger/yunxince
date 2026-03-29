package com.yunxince.intelligentsoul.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/4 22:40
 */
// 事件发布者类
@Service
public class FileDeleteEventPublisher {
    private final ApplicationEventPublisher eventPublisher;

    public FileDeleteEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    // 发布文件删除事件
    public void publishFileDeleteEvent(String filePath) {
        FileDeleteEvent event = new FileDeleteEvent(this, filePath);
        eventPublisher.publishEvent(event);
    }
}