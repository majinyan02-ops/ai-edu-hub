package com.eduhub.common.utils;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 集合工具类
 */
public class CollUtils {

    public static boolean isEmpty(Collection<?> coll) {
        return coll == null || coll.isEmpty();
    }

    public static boolean isNotEmpty(Collection<?> coll) {
        return !isEmpty(coll);
    }

    /**
     * 交集
     */
    public static <T> List<T> intersection(Collection<T> a, Collection<T> b) {
        if (isEmpty(a) || isEmpty(b)) {
            return List.of();
        }
        Set<T> setB = Set.copyOf(b);
        return a.stream().filter(setB::contains).collect(Collectors.toList());
    }

    /**
     * 差集 (a - b)
     */
    public static <T> List<T> difference(Collection<T> a, Collection<T> b) {
        if (isEmpty(a)) {
            return List.of();
        }
        if (isEmpty(b)) {
            return List.copyOf(a);
        }
        Set<T> setB = Set.copyOf(b);
        return a.stream().filter(e -> !setB.contains(e)).collect(Collectors.toList());
    }
}