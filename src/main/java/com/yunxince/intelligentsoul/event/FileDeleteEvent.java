package com.yunxince.intelligentsoul.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/4 22:39
 */
// 自定义文件删除事件类
public class FileDeleteEvent extends ApplicationEvent {
    private final String filePath;

    public FileDeleteEvent(Object source, String filePath) {
        super(source);
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}