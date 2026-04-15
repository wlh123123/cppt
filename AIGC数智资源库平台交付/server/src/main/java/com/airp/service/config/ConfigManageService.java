package com.airp.service.config;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.config.StorageConfig;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpSysConfigMapper;
import com.airp.model.dto.response.config.ConfigItemVO;
import com.airp.model.entity.config.AirpSysConfig;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * ConfigManageService
 *
 * <p>配置中心服务：提供配置项查询与批量更新能力。</p>
 */
@Service
public class ConfigManageService {

    private static final Logger log = LoggerFactory.getLogger(ConfigManageService.class);

    private static final String STORAGE_CONFIG_KEY = "storage";

    @Autowired
    private AirpSysConfigMapper airpSysConfigMapper;

    @Autowired
    private StorageConfig storageConfig;

    /**
     * 查询配置项列表。
     *
     * @param configKey 配置项标识（可选）
     * @return 配置项列表
     */
    public List<ConfigItemVO> listConfigVOs(String configKey) {
        List<AirpSysConfig> configs = listConfigs(configKey);
        if (CollectionUtils.isEmpty(configs)) {
            return Collections.emptyList();
        }
        List<ConfigItemVO> voList = new ArrayList<>(configs.size());
        for (AirpSysConfig config : configs) {
            voList.add(convertToVO(config));
        }
        return voList;
    }

    private List<AirpSysConfig> listConfigs(String configKey) {
        List<AirpSysConfig> configs = airpSysConfigMapper.selectConfigs(StringUtils.trimToNull(configKey));
        if (configs == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(configs);
    }

    /**
     * 批量更新配置项。
     *
     * @param configList 配置项集合
     * @return 成功更新的数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateConfigs(List<AirpSysConfig> configList) {
        if (CollectionUtils.isEmpty(configList)) {
            return 0;
        }
        String userId = null;
        String username = null;
        try {
            userId = String.valueOf(SecurityUtils.getUserId());
        } catch (Exception ignored) {
        }
        try {
            username = SecurityUtils.getUsername();
        } catch (Exception ignored) {
        }
        Date now = new Date();
        int affected = 0;
        for (AirpSysConfig item : configList) {
            if (item == null || StringUtils.isBlank(item.getConfigKey())) {
                continue;
            }
            String key = item.getConfigKey().trim();
            StorageConfig pendingStorageConfig = null;
            if (isStorageConfig(key)) {
                pendingStorageConfig = parseStorageConfig(item.getConfigContent());
            }
            AirpSysConfig update = new AirpSysConfig();
            update.setConfigKey(key);
            update.setConfigContent(item.getConfigContent());
            update.setRemark(item.getRemark());
            update.setDelFlag(StringUtils.defaultIfBlank(item.getDelFlag(), "0"));
            update.setUpdateBy(userId);
            update.setUpdateUser(username);
            update.setUpdateTime(now);
            int rows = airpSysConfigMapper.updateConfig(update);
            if (rows <= 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, "配置项不存在：" + item.getConfigKey());
            }
            affected += rows;
            if (pendingStorageConfig != null) {
                storageConfig.overwriteWith(pendingStorageConfig);
                log.info("Storage 配置已更新并同步至内存");
            }
        }
        return affected;
    }

    private ConfigItemVO convertToVO(AirpSysConfig entity) {
        ConfigItemVO vo = new ConfigItemVO();
        BeanUtils.copyProperties(entity, vo, "createBy", "createUser", "createTime", "updateBy", "updateUser", "updateTime");
        VOConverterUtils.convertAuditFieldsFromEntity(vo, entity);
        vo.setRemark(entity.getRemark());
        return vo;
    }

    public void initializeStorageConfig() {
        List<AirpSysConfig> configs = listConfigs(STORAGE_CONFIG_KEY);
        if (CollectionUtils.isEmpty(configs)) {
            log.info("配置中心未提供 storage 配置，沿用默认配置");
            return;
        }
        AirpSysConfig config = configs.get(0);
        try {
            StorageConfig parsed = StorageConfig.parse(config.getConfigContent());
            storageConfig.overwriteWith(parsed);
            log.info("已从配置中心加载 storage 配置");
        } catch (IOException e) {
            log.warn("初始化 storage 配置失败，将继续使用默认配置: {}", e.getMessage());
        }
    }

    private boolean isStorageConfig(String configKey) {
        return configKey != null && STORAGE_CONFIG_KEY.equalsIgnoreCase(configKey);
    }

    private StorageConfig parseStorageConfig(String json) {
        try {
            return StorageConfig.parse(json);
        } catch (IOException e) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "存储配置内容格式不正确: " + e.getMessage());
        }
    }
}