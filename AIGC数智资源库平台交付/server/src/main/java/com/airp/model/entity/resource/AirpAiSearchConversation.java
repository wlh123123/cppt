package com.airp.model.entity.resource;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * AI检索对话历史实体类
 * 
 * @author airp
 * @since 2025-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AirpAiSearchConversation {
    
    /** 对话ID */
    private Long conversationId;
    
    /** 对话标题 */
    private String conversationTitle;
    
    /** 创建者 */
    private String createBy;
    
    /** 创建用户 */
    private String createUser;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    /** 更新者 */
    private String updateBy;
    
    /** 更新用户 */
    private String updateUser;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    
    /** 删除标志（0代表存在 1代表删除） */
    private String delFlag;
}



