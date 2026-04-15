package com.airp.common.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * DateUtils
 * 
 * <p>日期时间工具：提供格式化、解析与便捷获取方法。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
public class DateUtils {
    
    /** 年月日时分秒格式 */
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    
    /** 年月日格式 */
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    
    /** 时分秒格式 */
    public static final String HH_MM_SS = "HH:mm:ss";
    
    /**
     * 将日期字符串按给定格式解析为 Date。
     * @param dateString 日期字符串
     * @param format 日期格式
     * @return 解析后的日期，失败返回 null
     */
    public static Date parseDate(String dateString, String format) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            return sdf.parse(dateString);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 将日期格式化为字符串。
     * @param format 日期格式
     * @param date 日期对象
     * @return 格式化后的字符串，失败或空日期返回空串
     */
    public static String parseDateToStr(String format, Date date) {
        if (date == null) {
            return "";
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            return sdf.format(date);
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 获取当前时间按照指定格式格式化后的字符串。
     * @param format 日期格式
     * @return 当前时间的格式化字符串
     */
    public static String getCurrentDateStr(String format) {
        return parseDateToStr(format, new Date());
    }
    
    /**
     * 获取当前日期路径（yyyy/MM/dd），常用于按日分目录存储。
     * @return 日期路径
     */
    public static String datePath() {
        Date now = new Date();
        return parseDateToStr("yyyy/MM/dd", now);
    }
    
    /**
     * 获取当前时间戳（毫秒）。
     * @return 当前时间戳
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }
}