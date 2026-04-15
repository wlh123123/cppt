package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpCourseCatalogHomeworkSettingMapper;
import com.airp.model.entity.course.AirpCourseCatalogHomeworkSetting;
// 去接口化
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * AirpCourseCatalogHomeworkSettingServiceImpl
 * 
 * <p>目录-作业设置服务实现，提供目录作业规则的查询与保存能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpCourseCatalogHomeworkSettingServiceImpl {

    @Autowired
    private AirpCourseCatalogHomeworkSettingMapper mapper;

    /**
     * 根据目录ID查询作业设置。
     *
     * @param catalogId 目录ID
     * @return 目录作业设置，若不存在返回 null
     */
    public AirpCourseCatalogHomeworkSetting getByCatalogId(Long catalogId) {
        if (catalogId == null || catalogId <= 0) {
            return null;
        }
        return mapper.selectByCatalogId(catalogId);
    }

    /**
     * 保存或更新目录作业设置（幂等）。
     *
     * @param setting 设置实体，需包含目录ID
     * @return 是否成功
     */
    public boolean saveOrUpdate(AirpCourseCatalogHomeworkSetting setting) {
        if (setting == null || setting.getCatalogId() == null || setting.getCatalogId() <= 0) {
            return false;
        }
        
        // 设置操作人信息
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        
        setting.setCreateBy(userId);
        setting.setCreateUser(username);
        setting.setUpdateBy(userId);
        setting.setUpdateUser(username);
        
        return mapper.upsert(setting) > 0;
    }
}

