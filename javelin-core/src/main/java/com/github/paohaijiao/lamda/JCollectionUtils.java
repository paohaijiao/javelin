/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Copyright (c) [2025-2099] Martin (goudingcheng@gmail.com)
 */
package com.github.paohaijiao.lamda;

import java.util.*;
import java.util.stream.Collectors;

public final class JCollectionUtils {

    private JCollectionUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    private static <T> boolean isBlank(Collection<T> source) {
        return source == null || source.isEmpty();
    }

    public static <T> List<List<T>> chunk(List<T> source, int size) {
        if (isBlank(source) || size <= 0) {
            return Collections.emptyList();
        }
        List<List<T>> result = new ArrayList<List<T>>();
        for (int from = 0; from < source.size(); from += size) {
            int to = Math.min(from + size, source.size());
            result.add(new ArrayList<T>(source.subList(from, to)));
        }
        return result;
    }

    public static <T> List<T> page(List<T> source, int pageNum, int pageSize) {
        if (isBlank(source) || pageNum < 1 || pageSize <= 0) {
            return Collections.emptyList();
        }
        long from = (long) (pageNum - 1) * pageSize;
        if (from >= source.size()) {
            return Collections.emptyList();
        }
        int end = (int) Math.min(from + pageSize, source.size());
        return new ArrayList<T>(source.subList((int) from, end));
    }

    public static <T> List<Map.Entry<Integer, T>> zipWithIndex(List<T> source) {
        if (isBlank(source)) {
            return Collections.emptyList();
        }
        List<Map.Entry<Integer, T>> result = new ArrayList<Map.Entry<Integer, T>>(source.size());
        for (int i = 0; i < source.size(); i++) {
            result.add(new AbstractMap.SimpleImmutableEntry<Integer, T>(i, source.get(i)));
        }
        return result;
    }

    public static <T> List<T> union(Collection<T> first, Collection<T> second) {
        LinkedHashSet<T> set = new LinkedHashSet<T>();
        if (first != null) {
            set.addAll(first);
        }
        if (second != null) {
            set.addAll(second);
        }
        return new ArrayList<T>(set);
    }

    public static <T> List<T> intersection(Collection<T> first, Collection<T> second) {
        if (isBlank(first) || isBlank(second)) {
            return Collections.emptyList();
        }
        Set<T> other = second instanceof Set ? (Set<T>) second : new LinkedHashSet<T>(second);
        LinkedHashSet<T> result = new LinkedHashSet<T>();
        for (T item : first) {
            if (other.contains(item)) {
                result.add(item);
            }
        }
        return new ArrayList<T>(result);
    }

    public static <T> List<T> difference(Collection<T> first, Collection<T> second) {
        if (isBlank(first)) {
            return Collections.emptyList();
        }
        Set<T> excluded = isBlank(second) ? Collections.<T>emptySet()
                : (second instanceof Set ? (Set<T>) second : new LinkedHashSet<T>(second));
        List<T> result = new ArrayList<T>();
        for (T item : first) {
            if (!excluded.contains(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public static <T> Map<T, Long> frequency(Collection<T> source) {
        if (isBlank(source)) {
            return Collections.emptyMap();
        }
        return source.stream().collect(Collectors.groupingBy(item -> item, LinkedHashMap::new, Collectors.counting()));
    }
}
