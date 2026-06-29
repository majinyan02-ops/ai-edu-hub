package com.eduhub.common.utils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 对象属性拷贝工具
 */
public class BeanUtils {

    /**
     * 拷贝对象属性
     */
    public static <T> T copyBean(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            org.springframework.beans.BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("Bean copy failed", e);
        }
    }

    /**
     * 拷贝列表
     */
    public static <T, R> List<R> copyList(List<T> sourceList, Class<R> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return List.of();
        }
        return sourceList.stream()
                .map(s -> copyBean(s, targetClass))
                .collect(Collectors.toList());
    }
}