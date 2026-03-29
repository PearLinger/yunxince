package com.yunxince.intelligentsoul.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunxince.intelligentsoul.common.util.JsonUtils;
import com.yunxince.intelligentsoul.common.util.SnowflakeIdFactory;
import com.yunxince.intelligentsoul.constants.SystemConstants;
import com.yunxince.intelligentsoul.dto.ConfigAddServerDTO;
import com.yunxince.intelligentsoul.dto.RemoteServerDTO;
import com.yunxince.intelligentsoul.entity.Metadata;
import com.yunxince.intelligentsoul.entity.po.ConfigPO;
import com.yunxince.intelligentsoul.enums.MetaDataTypeEnum;
import com.yunxince.intelligentsoul.mapper.ConfigMapper;
import com.yunxince.intelligentsoul.service.IConfigService;
import com.yunxince.intelligentsoul.service.MetadataService;
import com.yunxince.intelligentsoul.web.AuthorizationDataUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Service
@Slf4j
public class ConfigServiceImpl implements IConfigService {


    @Resource
    private ConfigMapper configMapper;

    @Resource
    MetadataService metadataService;


    @Override
    public ConfigPO getConfig(String key) {
        return configMapper.selectOne(new LambdaQueryWrapper<ConfigPO>().eq(ConfigPO::getConfigKey,key).last("LIMIT 1"));
    }

    @Override
    public void saveConfig(ConfigPO configPO) {
        if (configPO != null) {
            configMapper.insert(configPO);
        }
    }

    @Override
    public void saveLocalNameAndLocalUid(String uid,String name) {
        if (StrUtil.isAllNotBlank(uid,name)) {
            ConfigPO configLocalNamePO = new ConfigPO();
            configLocalNamePO.setConfigKey(SystemConstants.LOCAL_NAME);
            configLocalNamePO.setConfigValue(name);
            ConfigPO configPoLocalUid = new ConfigPO();
            configPoLocalUid.setConfigKey(SystemConstants.LOCAL_UID);
            configPoLocalUid.setConfigValue(uid);
            this.saveConfig(configPoLocalUid);
            this.saveConfig(configLocalNamePO);
        }
    }

    @Override
    public List<ConfigPO> listConfig() {
        return null;
    }

    @Override
    public Boolean addServerUrl(ConfigAddServerDTO dto) {
        Metadata one = metadataService.getOne(Wrappers.<Metadata>lambdaQuery().eq(Metadata::getType,MetaDataTypeEnum.SYN_TOKEN.getValue()),false);
        if (one == null) {
            return false;
        }
        RemoteServerDTO remoteServerDTO = new RemoteServerDTO();
        remoteServerDTO.setUrl(dto.getUrl());
        remoteServerDTO.setToken(one.getData());
        ConfigPO configPO = new ConfigPO();
        configPO.setConfigKey("REMOTE_SERVER");
        configPO.setConfigValue(JsonUtils.toJson(remoteServerDTO));
        configPO.setId(SnowflakeIdFactory.SNOW.nextId());
        configPO.setCreateTime(System.currentTimeMillis());
        configPO.setUpdateTime(System.currentTimeMillis());
        configPO.setCreateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        configPO.setUpdateUserId(AuthorizationDataUtil.getRequestData().getUserId());
        configPO.setNote(dto.getNote());
        configMapper.delete(Wrappers.<ConfigPO>lambdaQuery().eq(ConfigPO::getConfigKey,"REMOTE_SERVER"));
        configMapper.insert(configPO);
        return true;
    }

    @Override
    public ConfigPO getServerUrl() {
        return configMapper.selectOne(Wrappers.<ConfigPO>lambdaQuery().eq(ConfigPO::getConfigKey,"REMOTE_SERVER"));
    }
}
