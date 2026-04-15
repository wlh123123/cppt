package com.airp.model.enums;

import lombok.Getter;

/**
 * 课程类型枚举
 * 
 * <p>用于定义课程分组表中的 course_type 字段值</p>
 * 
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Getter
public enum CourseType {
    
    /** 普通课程 */
    COURSE("0", "普通课程"),
    
    /** 微课 */
    MICRO_COURSE("1", "微课");
    
    /** 类型代码（数据库存储值） */
    private final String code;
    
    /** 类型描述 */
    private final String description;
    
    CourseType(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 根据类型代码获取枚举
     * 
     * @param code 类型代码
     * @return 枚举值，如果不存在则返回null
     */
    public static CourseType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CourseType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
    
    /**
     * 判断是否为普通课程
     * 
     * @return 是否为普通课程
     */
    public boolean isCourse() {
        return this == COURSE;
    }
    
    /**
     * 判断是否为微课
     * 
     * @return 是否为微课
     */
    public boolean isMicroCourse() {
        return this == MICRO_COURSE;
    }
}



































