package com.yunxince.intelligentsoul.helper;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yunxince.intelligentsoul.dto.UserTokenStateDTO;
import com.yunxince.intelligentsoul.vo.UserTokenStateVO;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/11 23:07
 */
public class TokenHelper {
    private static Cache<Long,UserTokenStateDTO> cacheUserTokenStateMap = Caffeine.newBuilder()
            .initialCapacity(100)
            .expireAfterWrite(600,TimeUnit.MINUTES) // 设置写入后 300 分钟过期
            .maximumSize(100000) // 设置缓存最大条目数为 10000
            .build();

    public static void addToken(Long userId,UserTokenStateDTO dto) {
        cacheUserTokenStateMap.put(userId,dto);
    }

    public static UserTokenStateDTO getToken(Long userId) {
        return cacheUserTokenStateMap.getIfPresent(userId);
    }

    public static void removeToken(Long userId) {
        cacheUserTokenStateMap.invalidate(userId);
    }
}
