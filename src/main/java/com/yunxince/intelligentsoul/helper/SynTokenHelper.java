package com.yunxince.intelligentsoul.helper;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yunxince.intelligentsoul.query.UpperComputerRegisterQuery;
import com.yunxince.intelligentsoul.service.UpperComputerRegisterService;
import com.yunxince.intelligentsoul.vo.UpperComputerRegisterVO;
import com.yunxince.intelligentsoul.web.GlobalRequestConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/2/9 20:25
 */
@Service
@Slf4j
public class SynTokenHelper {
    @Resource
    UpperComputerRegisterService upperComputerRegisterService;

    Cache<String,Boolean> cache = Caffeine.newBuilder()
            .initialCapacity(100)
            .expireAfterWrite(300,TimeUnit.MINUTES) // 设置写入后 300 分钟过期
            .maximumSize(10000) // 设置缓存最大条目数为 10000
            .build();
    public void removeToken(String uid) {
        if (StrUtil.isNotBlank(uid)) {
            cache.invalidate(uid);
        }
    }

    public Boolean synTokenAgree(String token) {
        if (StrUtil.isBlank(token)) {
            return false;
        }
        String uid = "";
        try {
            JWTPayload payload = JWTUtil.parseToken(token).getPayload();
            uid = (String)payload.getClaim(GlobalRequestConstant.UID);
            if (StrUtil.isBlank(uid)) {
                return false;
            }
            Boolean aBoolean = cache.getIfPresent(uid);
            if (aBoolean != null) {
                return aBoolean;
            }
        } catch (Exception e) {
            log.error("synTokenAgree 解析token失败",e);
            return false;
        }
        UpperComputerRegisterQuery queryUpperComputerRegisterDTO = new UpperComputerRegisterQuery();
        queryUpperComputerRegisterDTO.setUid(uid);
        List<UpperComputerRegisterVO> upperComputerRegisterVOS = upperComputerRegisterService.queryList(queryUpperComputerRegisterDTO);
        if (CollectionUtil.isEmpty(upperComputerRegisterVOS)) {
            cache.put(uid,false);
            return false;
        }
        cache.put(uid,upperComputerRegisterVOS.get(0).getAgree());
        return upperComputerRegisterVOS.get(0).getAgree();
    }
}
