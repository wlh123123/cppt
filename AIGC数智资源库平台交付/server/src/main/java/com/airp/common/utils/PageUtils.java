package com.airp.common.utils;

import com.airp.model.dto.response.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * PageUtils
 * 
 * <p>分页工具类：提供统一的分页查询封装，确保分页信息正确传递。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/30
 */
public class PageUtils {

    /**
     * 执行分页查询并返回分页结果
     * 
     * <p>统一处理分页逻辑：</p>
     * <ol>
     *   <li>启动PageHelper分页</li>
     *   <li>执行查询（返回原始数据类型）</li>
     *   <li>从PageInfo获取总数</li>
     *   <li>对数据进行转换（如果需要）</li>
     *   <li>构建PageResult返回</li>
     * </ol>
     * 
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @param queryFunction 查询函数（返回原始数据类型）
     * @return 分页结果
     * @param <T> 原始数据类型
     * @param <R> 转换后的数据类型
     */
    public static <T, R> PageResult<R> pageQuery(
            Integer page,
            Integer size,
            Function<Void, List<T>> queryFunction,
            Function<T, R> converter) {
        
        // 启动分页（必须在查询前调用）
        PageHelper.startPage(page, size);
        
        // 执行查询
        List<T> rawList = queryFunction.apply(null);
        
        // 从PageInfo获取分页信息（必须在数据转换前获取）
        PageInfo<T> pageInfo = new PageInfo<>(rawList);
        
        // 数据转换
        List<R> convertedList;
        if (converter != null) {
            convertedList = rawList.stream()
                    .map(converter)
                    .collect(Collectors.toList());
        } else {
            @SuppressWarnings("unchecked")
            List<R> uncheckedList = (List<R>) rawList;
            convertedList = uncheckedList;
        }
        
        // 构建分页结果（使用原始查询的总数）
        return PageResult.of(convertedList, page, size, pageInfo.getTotal());
    }

    /**
     * 执行分页查询并返回分页结果（不需要数据转换）
     * 
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @param queryFunction 查询函数
     * @return 分页结果
     * @param <T> 数据类型
     */
    public static <T> PageResult<T> pageQuery(
            Integer page,
            Integer size,
            Function<Void, List<T>> queryFunction) {
        return pageQuery(page, size, queryFunction, null);
    }

    /**
     * 从PageInfo构建PageResult（用于Service层已经返回PageInfo的场景）
     * 
     * @param pageInfo PageInfo对象
     * @param page 页码
     * @param size 每页大小
     * @return PageResult对象
     * @param <T> 数据类型
     */
    public static <T> PageResult<T> fromPageInfo(PageInfo<T> pageInfo, Integer page, Integer size) {
        return PageResult.of(pageInfo.getList(), page, size, pageInfo.getTotal());
    }
}













































































