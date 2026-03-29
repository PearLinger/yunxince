package com.yunxince.intelligentsoul.context;

import cn.hutool.core.util.StrUtil;
import com.github.benmanes.caffeine.cache.*;
import com.yunxince.intelligentsoul.dto.AiTransferRuleContextDTO;
import com.yunxince.intelligentsoul.dto.AiTransferRulesDataDTO;
import com.yunxince.intelligentsoul.event.FileDeleteEventPublisher;
import com.yunxince.intelligentsoul.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/4/5 15:48
 */
@Service
@Slf4j
public class AiTransferRulesContext {
    @Resource
    FileDeleteEventPublisher fileDeleteEventPublisher;

    public Cache<String,AiTransferRuleContextDTO> cacheAiTransferRule = Caffeine.newBuilder()
            .expireAfterWrite(120, TimeUnit.MINUTES)
            .removalListener(new RemovalListener<String,AiTransferRuleContextDTO>() {
                @Override
                public void onRemoval(String key,AiTransferRuleContextDTO value,RemovalCause cause) {
                    if (value != null && value.getFirst() != null) {
                        AiTransferRulesDataDTO first = value.getFirst();
                        for (; ; ) {
                            if (StrUtil.isNotBlank(first.getAnswerMp3Path())) {
                                fileDeleteEventPublisher.publishFileDeleteEvent(first.getAnswerMp3Path());
                            }
                            first = first.getSon();
                            if (first == null) {
                                break;
                            }
                        }
                    }
                }
            })
            .build();

    public Cache<String,AiTransferRuleContextDTO> getCacheAiTransferRule() {
        return cacheAiTransferRule;
    }
}
