package com.airp.model.enums;

import lombok.Getter;

/**
 * 上传任务状态枚举
 * 
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Getter
public enum UploadTaskStatus {
    
    /** 分片上传中 */
    UPLOADING_CHUNKS("0", "分片上传中"),
    
    /** 分片上传完成 */
    CHUNKS_UPLOADED("1", "分片上传完成"),
    
    /** 合并中 */
    MERGING("2", "合并中"),
    
    /** 合并完成 */
    MERGED("3", "合并完成"),
    
    /** 上传OSS中 */
    UPLOADING_TO_OSS("4", "上传OSS中"),
    
    /** 已完成 */
    COMPLETED("5", "已完成"),
    
    /** 已失败 */
    FAILED("6", "已失败"),
    
    /** 已取消 */
    CANCELLED("7", "已取消");
    
    /** 状态码 */
    private final String code;
    
    /** 状态描述 */
    private final String description;
    
    UploadTaskStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 枚举值，如果不存在则返回null
     */
    public static UploadTaskStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (UploadTaskStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
    
    /**
     * 判断是否为已完成状态（已完成、已失败、已取消）
     * 
     * @return 是否为已完成状态
     */
    public boolean isFinished() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }
    
    /**
     * 判断是否为可上传OSS的状态（合并完成、上传OSS中）
     * 
     * @return 是否为可上传OSS的状态
     */
    public boolean canUploadToOss() {
        return this == MERGED || this == UPLOADING_TO_OSS;
    }
}




























































