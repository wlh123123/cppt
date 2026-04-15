package com.airp.common.utils;

import com.airp.model.dto.response.common.BaseResponseVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.service.org.cache.OrgUserCache;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * VO 转换工具类
 * 用于统一处理 BaseResponseVO 的审计字段转换
 * 
 * @author airp
 * @date 2025-11-07
 */
public class VOConverterUtils {

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat(DATE_TIME_PATTERN);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

    /**
     * 转换审计字段（从 Entity 的 String 类型转换为 BaseResponseVO）
     * 
     * @param vo 目标 VO（继承自 BaseResponseVO）
     * @param createBy 创建者ID（String）
     * @param createUser 创建者用户名（String）
     * @param createTime 创建时间（Date）
     * @param updateBy 更新者ID（String）
     * @param updateUser 更新者用户名（String）
     * @param updateTime 更新时间（Date）
     */
    public static void convertAuditFields(BaseResponseVO vo,
                                          String createBy, String createUser, Date createTime,
                                          String updateBy, String updateUser, Date updateTime) {
        createUser = resolveName(createBy, createUser);
        updateUser = resolveName(updateBy, updateUser);

        // 转换创建者信息
        if (createBy != null || createUser != null) {
            UserInfoVO createByVO = new UserInfoVO();
            createByVO.setUserId(createBy);
            createByVO.setUserName(createUser);
            vo.setCreateBy(createByVO);
        }

        // 转换更新者信息
        if (updateBy != null || updateUser != null) {
            UserInfoVO updateByVO = new UserInfoVO();
            updateByVO.setUserId(updateBy);
            updateByVO.setUserName(updateUser);
            vo.setUpdateBy(updateByVO);
        }

        // 转换时间字段
        if (createTime != null) {
            vo.setCreateTime(DATE_FORMAT.format(createTime));
        }

        if (updateTime != null) {
            vo.setUpdateTime(DATE_FORMAT.format(updateTime));
        }
    }

    /**
     * 转换审计字段（从 LocalDateTime 类型转换为 BaseResponseVO）
     * 
     * @param vo 目标 VO（继承自 BaseResponseVO）
     * @param createBy 创建者ID（String）
     * @param createUser 创建者用户名（String）
     * @param createTime 创建时间（LocalDateTime）
     * @param updateBy 更新者ID（String）
     * @param updateUser 更新者用户名（String）
     * @param updateTime 更新时间（LocalDateTime）
     */
    public static void convertAuditFields(BaseResponseVO vo,
                                          String createBy, String createUser, LocalDateTime createTime,
                                          String updateBy, String updateUser, LocalDateTime updateTime) {
        createUser = resolveName(createBy, createUser);
        updateUser = resolveName(updateBy, updateUser);

        // 转换创建者信息
        if (createBy != null || createUser != null) {
            UserInfoVO createByVO = new UserInfoVO();
            createByVO.setUserId(createBy);
            createByVO.setUserName(createUser);
            vo.setCreateBy(createByVO);
        }

        // 转换更新者信息
        if (updateBy != null || updateUser != null) {
            UserInfoVO updateByVO = new UserInfoVO();
            updateByVO.setUserId(updateBy);
            updateByVO.setUserName(updateUser);
            vo.setUpdateBy(updateByVO);
        }

        // 转换时间字段
        if (createTime != null) {
            vo.setCreateTime(createTime.format(DATE_TIME_FORMATTER));
        }

        if (updateTime != null) {
            vo.setUpdateTime(updateTime.format(DATE_TIME_FORMATTER));
        }
    }

    /**
     * 从 Entity 转换审计字段（适用于继承 BaseEntity 的实体类）
     * 
     * @param vo 目标 VO（继承自 BaseResponseVO）
     * @param entity 源实体（继承自 BaseEntity）
     */
    public static void convertAuditFieldsFromEntity(BaseResponseVO vo, Object entity) {
        try {
            // 使用反射获取字段值
            java.lang.reflect.Method getCreateBy = entity.getClass().getMethod("getCreateBy");
            java.lang.reflect.Method getCreateUser = entity.getClass().getMethod("getCreateUser");
            java.lang.reflect.Method getCreateTime = entity.getClass().getMethod("getCreateTime");
            java.lang.reflect.Method getUpdateBy = entity.getClass().getMethod("getUpdateBy");
            java.lang.reflect.Method getUpdateUser = entity.getClass().getMethod("getUpdateUser");
            java.lang.reflect.Method getUpdateTime = entity.getClass().getMethod("getUpdateTime");

            String createBy = (String) getCreateBy.invoke(entity);
            String createUser = (String) getCreateUser.invoke(entity);
            Date createTime = (Date) getCreateTime.invoke(entity);
            String updateBy = (String) getUpdateBy.invoke(entity);
            String updateUser = (String) getUpdateUser.invoke(entity);
            Date updateTime = (Date) getUpdateTime.invoke(entity);

            convertAuditFields(vo, createBy, createUser, createTime, updateBy, updateUser, updateTime);
        } catch (Exception e) {
            // 如果反射失败，忽略（可能是字段不存在）
        }
    }
    private static String resolveName(String userId, String fallback) {
        OrgUserCache cache = OrgUserCache.getInstance();
        if (cache == null || StringUtils.isBlank(userId)) {
            return fallback;
        }
        String cachedName = cache.getDisplayName(userId);
        if (StringUtils.isNotBlank(cachedName)) {
            return cachedName;
        }
        return fallback;
    }
}

