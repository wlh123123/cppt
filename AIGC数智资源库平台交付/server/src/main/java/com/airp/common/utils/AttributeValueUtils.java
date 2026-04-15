package com.airp.common.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 属性值工具类
 * 
 * <p>用于处理编目属性值的格式转换，支持JSON数组和逗号分隔符两种格式（兼容旧数据）</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/22
 */
public class AttributeValueUtils {

    private static final Logger logger = LoggerFactory.getLogger(AttributeValueUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将属性值字符串解析为List
     * 
     * <p>自动识别格式：
     * <ul>
     *   <li>JSON数组格式：["河南,", "广东"] -> ["河南,", "广东"]</li>
     *   <li>逗号分隔格式：河南,广东 -> ["河南", "广东"]</li>
     * </ul>
     * </p>
     * 
     * @param attributeValue 属性值字符串
     * @return 属性值列表
     */
    public static List<String> parseAttributeValue(String attributeValue) {
        if (attributeValue == null || attributeValue.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String trimmedValue = attributeValue.trim();
        
        // 判断是否为JSON数组格式（以 [ 开头，以 ] 结尾）
        if (trimmedValue.startsWith("[") && trimmedValue.endsWith("]")) {
            try {
                // 尝试解析JSON数组
                List<String> result = objectMapper.readValue(trimmedValue, new TypeReference<List<String>>() {});
                logger.debug("成功解析JSON数组格式属性值: {}", attributeValue);
                return result;
            } catch (Exception e) {
                logger.warn("解析JSON数组格式失败，降级为逗号分隔: {}, error: {}", attributeValue, e.getMessage());
                // JSON解析失败，降级为逗号分隔
            }
        }
        
        // 使用逗号分隔符解析（兼容旧数据）
        List<String> result = Arrays.stream(trimmedValue.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        
        logger.debug("使用逗号分隔符解析属性值: {} -> {}", attributeValue, result);
        return result;
    }

    /**
     * 将属性值List转换为JSON数组字符串
     * 
     * @param attributeValues 属性值列表
     * @return JSON数组字符串，如 ["河南,", "广东"]，转换失败返回null
     */
    public static String toJsonArrayString(List<String> attributeValues) {
        if (attributeValues == null || attributeValues.isEmpty()) {
            return null;
        }
        
        try {
            String result = objectMapper.writeValueAsString(attributeValues);
            logger.debug("成功转换为JSON数组: {} -> {}", attributeValues, result);
            return result;
        } catch (Exception e) {
            logger.error("转换为JSON数组失败: {}, error: {}", attributeValues, e.getMessage());
            // 降级为逗号分隔
            return String.join(",", attributeValues);
        }
    }

    /**
     * 将属性值List转换为逗号分隔字符串（兼容旧逻辑）
     * 
     * @param attributeValues 属性值列表
     * @return 逗号分隔字符串，如 "河南,广东"
     */
    @Deprecated
    public static String toCommaDelimitedString(List<String> attributeValues) {
        if (attributeValues == null || attributeValues.isEmpty()) {
            return null;
        }
        return String.join(",", attributeValues);
    }

    /**
     * 判断属性值字符串是否为JSON数组格式
     * 
     * @param attributeValue 属性值字符串
     * @return true=JSON数组格式，false=逗号分隔格式或空
     */
    public static boolean isJsonArrayFormat(String attributeValue) {
        if (attributeValue == null || attributeValue.trim().isEmpty()) {
            return false;
        }
        
        String trimmed = attributeValue.trim();
        return trimmed.startsWith("[") && trimmed.endsWith("]");
    }

    /**
     * 格式化属性值为显示字符串（用于前端展示）
     * 
     * @param attributeValue 属性值字符串
     * @param separator 分隔符，默认为 ", "
     * @return 格式化后的显示字符串
     */
    public static String formatForDisplay(String attributeValue, String separator) {
        if (attributeValue == null || attributeValue.trim().isEmpty()) {
            return "";
        }
        
        List<String> values = parseAttributeValue(attributeValue);
        String sep = (separator != null && !separator.isEmpty()) ? separator : ", ";
        return String.join(sep, values);
    }

    /**
     * 格式化属性值为显示字符串（使用默认分隔符 ", "）
     * 
     * @param attributeValue 属性值字符串
     * @return 格式化后的显示字符串
     */
    public static String formatForDisplay(String attributeValue) {
        return formatForDisplay(attributeValue, ", ");
    }
}




