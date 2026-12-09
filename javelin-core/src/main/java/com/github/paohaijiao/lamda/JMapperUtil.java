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
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class JMapperUtil {

    private JMapperUtil() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    public static <S, T> List<T> map(List<S> source, Function<? super S, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return source.stream().map(mapper).collect(Collectors.toList());
    }

    public static <S, T> List<T> mapList(List<S> source, Function<? super S, ? extends T> mapper) {
        return map(source, mapper);
    }

    public static <S, T> List<T> map(List<S> source, Predicate<? super S> predicate, Function<? super S, ? extends T> mapper) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return source.stream().filter(predicate).map(mapper).collect(Collectors.toList());
    }

    public static <S, T> List<T> mapNotNull(List<S> source, Function<? super S, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return source.stream().map(mapper).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static <S, T> Set<T> mapToSet(List<S> source, Function<? super S, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptySet();
        }
        return source.stream().map(mapper).collect(Collectors.toSet());
    }

    public static <S, K, V> Map<K, V> mapToMap(List<S> source, Function<? super S, ? extends K> keyMapper, Function<? super S, ? extends V> valueMapper) {
        return mapToMap(source, keyMapper, valueMapper, (first, second) -> first);
    }

    public static <S, K, V> Map<K, V> mapToMap(List<S> source, Function<? super S, ? extends K> keyMapper, Function<? super S, ? extends V> valueMapper, BinaryOperator<V> mergeFunction) {
        Objects.requireNonNull(keyMapper, "keyMapper must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        Objects.requireNonNull(mergeFunction, "mergeFunction must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return source.stream().collect(Collectors.toMap(keyMapper, valueMapper, mergeFunction, LinkedHashMap::new));
    }

    public static <S, K> Map<K, List<S>> groupBy(List<S> source, Function<? super S, ? extends K> classifier) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return source.stream().collect(Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.toList()));
    }

    public static <S, K, V> Map<K, List<V>> groupBy(List<S> source, Function<? super S, ? extends K> classifier, Function<? super S, ? extends V> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return source.stream().collect(Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.mapping(valueMapper, Collectors.toList())));
    }

    public static <S, T> List<T> flatMap(List<S> source, Function<? super S, ? extends Collection<? extends T>> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return source.stream()
                .flatMap(item -> {
                    Collection<? extends T> collection = mapper.apply(item);
                    return (collection == null ? Collections.<T>emptyList() : collection).stream();
                })
                .collect(Collectors.toList());
    }

    public static <S> String join(List<S> source, Function<? super S, String> mapper, String delimiter) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null || source.isEmpty()) {
            return "";
        }
        return source.stream().map(mapper).filter(Objects::nonNull).collect(Collectors.joining(delimiter));
    }

    public static <S, T> Optional<T> mapIfPresent(Optional<S> source, Function<? super S, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        if (source == null) {
            return Optional.empty();
        }
        return source.flatMap(value -> Optional.ofNullable(mapper.apply(value)));
    }

    public static <S, T> T mapOrElse(Optional<S> source, Function<? super S, ? extends T> mapper, T defaultValue) {
        return JMapperUtil.<S, T>mapIfPresent(source, mapper).orElse(defaultValue);
    }
}
