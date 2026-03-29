package com.yunxince.intelligentsoul.service;

import com.yunxince.intelligentsoul.dto.ConfigAddServerDTO;
import com.yunxince.intelligentsoul.entity.po.ConfigPO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
public interface IConfigService  {

    ConfigPO getConfig(String key);

    void saveConfig(ConfigPO configPO);

    void saveLocalNameAndLocalUid(String uid,String name);

    List<ConfigPO> listConfig();

    Boolean addServerUrl(ConfigAddServerDTO dto);

    ConfigPO getServerUrl();

}
