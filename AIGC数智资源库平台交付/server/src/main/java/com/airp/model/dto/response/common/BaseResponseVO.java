package com.airp.model.dto.response.common;

import lombok.Data;

/**
 * 基础审计信息VO
 * 包含创建人、更新人、创建时间、更新时间等公共字段
 * 
 * @author airp
 * @date 2025-01-XX
 */
@Data
public class BaseResponseVO {
    
    /** 创建者 */
    private UserInfoVO createBy;
    
    /** 更新者 */
    private UserInfoVO updateBy;
    
    /** 创建时间（格式：yyyy-MM-dd HH:mm:ss） */
    private String createTime;
    
    /** 更新时间（格式：yyyy-MM-dd HH:mm:ss） */
    private String updateTime;
}

