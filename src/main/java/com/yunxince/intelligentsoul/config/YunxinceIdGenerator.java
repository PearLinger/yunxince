package com.yunxince.intelligentsoul.config;

import cn.hutool.core.util.NumberUtil;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.yunxince.intelligentsoul.common.IDGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class YunxinceIdGenerator implements IdentifierGenerator {

    @Override
    public Number nextId(Object entity) {
        return NumberUtil.toBigDecimal(IDGenerator.SNOW_FLAKE_STRING.generate());
    }

    @Override
    public String nextUUID(Object entity) {
        return IDGenerator.SNOW_FLAKE_STRING.generate();
    }

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 10; i++) {
            Thread.sleep(1);
            System.out.println(IDGenerator.SNOW_FLAKE_STRING.generate());
        }
    }
}