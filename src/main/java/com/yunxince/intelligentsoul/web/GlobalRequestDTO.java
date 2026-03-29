package com.yunxince.intelligentsoul.web;

import com.yunxince.intelligentsoul.common.BizException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 全局请求参数 param
 *
 * @author tangsq
 */
@Builder
@Data
@AllArgsConstructor
@Slf4j
public class GlobalRequestDTO implements Cloneable {
    /**
     * uid
     */
    private String uid;

    /**
     * 用户id
     */
    private Long userId;
    /**
     * 电话
     */
    private String phone;

    private String token;

    private String username;

    private String ip;


    public GlobalRequestDTO() {

    }



    /**
     * GlobalRequestDTO 拷贝
     *
     * @return
     */
    @Override
    public GlobalRequestDTO clone() {
        try {
            // 没有用二进制码流拷贝是因为二进制码流耗时10毫秒效率比较差
            // 字段中如果存在对象，则需要补充拷贝逻辑
            // 例如，如果有一个 List 类型的字段，需要创建一个新的list字段并将原始列表的元素逐个复制到其中
            return (GlobalRequestDTO) super.clone();
        } catch (CloneNotSupportedException e) {
            log.error("拷贝对象失败", e);
            throw new BizException("CLONE_NOT_SUPPORTED_EXCEPTION", "拷贝对象失败");
        }
    }

}
