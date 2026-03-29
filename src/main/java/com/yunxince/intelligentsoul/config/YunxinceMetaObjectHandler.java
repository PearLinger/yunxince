package com.yunxince.intelligentsoul.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import com.yunxince.intelligentsoul.web.GlobalRequestDTO;
import org.apache.ibatis.reflection.MetaObject;

import static com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory.SNOW;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/1/10 21:14
 */
public class YunxinceMetaObjectHandler implements MetaObjectHandler {

    private static final String createTime = "createTime";

    private static final String updateTime = "updateTime";

    private static final String creatUserId = "createUserId";

    private static final String updateUserId = "updateUserId";

    private static final String uid = "uid";


    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.hasSetter(createTime)) {
            this.setFieldValByName(createTime, System.currentTimeMillis(), metaObject);
        }
        setUpdateTime(metaObject, SNOW.nextId());
        setUid(metaObject);
        GlobalRequestDTO requestData = AuthorizationDataUtil.getRequestData();
        Long userId = requestData.getUserId();
        if (userId != null) {
            if (metaObject.hasSetter(creatUserId)) {
                this.setFieldValByName(creatUserId, userId, metaObject);
            }
            if (metaObject.hasSetter(updateUserId)) {
                this.setFieldValByName(updateUserId, userId, metaObject);
            }
        } else {
            this.setFieldValByName(creatUserId, 0L, metaObject);
            this.setFieldValByName(updateUserId, 0L, metaObject);
        }

    }

    private void setUid(MetaObject metaObject) {
        if (metaObject.hasSetter(uid)) {
            Object fieldValByName = this.getFieldValByName(uid, metaObject);
            //uid为空，才走上下文中的uid
            if (fieldValByName == null) {
                this.setFieldValByName(uid, AuthorizationDataUtil.getRequestData().getUid(), metaObject);
            }
        }
    }

    /**
     * 为了避免麻烦,保证一致,统一强制雪花id作为更新时间
     *
     * @param metaObject 元对象
     * @param now        当前时间
     */
    private void setUpdateTime(MetaObject metaObject, long now) {
        if (metaObject.hasSetter(updateTime)) {
            this.setFieldValByName(updateTime, now, metaObject);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        setUpdateTime(metaObject, SNOW.nextId());
        setUid(metaObject);
        GlobalRequestDTO requestData = AuthorizationDataUtil.getRequestData();
        if (requestData != null) {
            if (metaObject.hasSetter(updateUserId)) {
                this.setFieldValByName(updateUserId, requestData.getUserId(), metaObject);
            }
        }
    }

}

