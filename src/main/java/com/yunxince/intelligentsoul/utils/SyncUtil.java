package com.yunxince.intelligentsoul.utils;

import cn.hutool.crypto.digest.MD5;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SyncUtil {


    /**
     * 对List<User>或List<Student>按ID排序后进行MD5哈希处理
     * @param objects 对象列表，对象必须有getId()方法
     * @return 整个列表的MD5哈希字符串（顺序无关）
     */
    public static String hashByIdMD5(List<?> objects)  {
        if (objects == null || objects.isEmpty()) {
            return null;
        }

        // 1. 按ID排序
        List<?> sorted = objects.stream()
                .sorted(Comparator.comparing(obj -> {
                    try {
                        return (String) obj.getClass().getMethod("getId").invoke(obj);
                    } catch (Exception e) {
                        throw new RuntimeException("对象必须包含getId()方法", e);
                    }
                }))
                .collect(Collectors.toList());

        // 2. 将排序后的列表转换为字符串
        String content = sorted.stream()
                .map(Object::toString)
                .collect(Collectors.joining(","));

        // 3. 计算MD5
        return MD5.create().digestHex(content);
    }


}
