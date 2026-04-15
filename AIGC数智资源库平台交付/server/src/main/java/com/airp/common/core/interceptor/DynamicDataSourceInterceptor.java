package com.airp.common.core.interceptor;

//import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DynamicDataSourceInterceptor
 *
 * <p>动态数据源拦截器</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2026/1/1
 */
//@Component
public class DynamicDataSourceInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(DynamicDataSourceInterceptor.class);

    private static final Map<String, String> KEY_TO_DS_MAPPING = new HashMap<>();

    static {
        // 建立URL标识与实际数据源名称的映射
        KEY_TO_DS_MAPPING.put("g1", "master");
        KEY_TO_DS_MAPPING.put("g2", "slave_1");
        KEY_TO_DS_MAPPING.put("g3", "slave_2");
        KEY_TO_DS_MAPPING.put("g4", "slave_3");
        KEY_TO_DS_MAPPING.put("g5", "slave_4");
        KEY_TO_DS_MAPPING.put("g6", "slave_5");
        KEY_TO_DS_MAPPING.put("g7", "slave_6");
        KEY_TO_DS_MAPPING.put("g8", "slave_7");
        KEY_TO_DS_MAPPING.put("g9", "slave_8");
    }

    // 定义你Header中标识数据源的key，例如：x-data-source
    private static final String HEADER_DATA_SOURCE_KEY = "x-data-source";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 从HTTP Header中获取数据源标识
        String headerValue = request.getHeader(HEADER_DATA_SOURCE_KEY);

        if (StringUtils.hasText(headerValue)) {
            // 2. 将Header值转换为对应的数据源名称
            String dataSourceName = KEY_TO_DS_MAPPING.get(headerValue.trim().toLowerCase());

            if (dataSourceName != null) {
                // 3. 切换到对应的数据源
                //DynamicDataSourceContextHolder.push(dataSourceName);
                log.debug("Header标识 {} → 切换到数据源: {}", headerValue, dataSourceName);
            } else {
                log.warn("Header标识 {} 无对应的数据源配置，使用默认数据源", headerValue);
            }
        } else {
            log.debug("请求未包含 {} Header，使用默认数据源", HEADER_DATA_SOURCE_KEY);
        }

        return true;
    }


//    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
//        String requestURI = request.getRequestURI();
//
//        // 从URL中提取g1, g2等标识
//        Pattern pattern = Pattern.compile(".*/(g[1-9])/.*");
//        Matcher matcher = pattern.matcher(requestURI);
//
//        if (matcher.find()) {
//            String urlKey = matcher.group(1);
//            String dataSourceName = KEY_TO_DS_MAPPING.get(urlKey);
//
//            if (dataSourceName != null) {
//                DynamicDataSourceContextHolder.push(dataSourceName);
//                log.debug("请求 {} → 使用数据源: {}", requestURI, dataSourceName);
//            } else {
//                log.warn("URL标识 {} 无对应的数据源配置，使用默认数据源", urlKey);
//            }
//        }
//
//        return true;
//    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理数据源标识
        //DynamicDataSourceContextHolder.clear();
    }
}
