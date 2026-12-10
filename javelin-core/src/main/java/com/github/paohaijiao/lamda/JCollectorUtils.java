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
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public final class JCollectorUtils {

    private JCollectorUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    private static <T> boolean isBlank(Collection<T> source) {
        return source == null || source.isEmpty();
    }

    public static <T, K> Collector<T, ?, Map<K, Long>> countingBy(Function<? super T, ? extends K> classifier) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.counting());
    }

    public static <T, K> Collector<T, ?, Map<K, Integer>> summingIntBy(Function<? super T, ? extends K> classifier, ToIntFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summingInt(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, Long>> summingLongBy(Function<? super T, ? extends K> classifier, ToLongFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summingLong(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, Double>> summingDoubleBy(Function<? super T, ? extends K> classifier, ToDoubleFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summingDouble(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, Double>> averagingBy(Function<? super T, ? extends K> classifier, ToDoubleFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.averagingDouble(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, IntSummaryStatistics>> summarizingIntBy(
            Function<? super T, ? extends K> classifier, ToIntFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summarizingInt(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, LongSummaryStatistics>> summarizingLongBy(Function<? super T, ? extends K> classifier, ToLongFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summarizingLong(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, DoubleSummaryStatistics>> summarizingDoubleBy(Function<? super T, ? extends K> classifier, ToDoubleFunction<? super T> valueMapper) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(valueMapper, "valueMapper must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.summarizingDouble(valueMapper));
    }

    public static <T, K> Collector<T, ?, Map<K, Optional<T>>> maxBy(Function<? super T, ? extends K> classifier, java.util.Comparator<? super T> comparator) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.maxBy(comparator));
    }

    public static <T, K> Collector<T, ?, Map<K, Optional<T>>> minBy(Function<? super T, ? extends K> classifier, java.util.Comparator<? super T> comparator) {
        Objects.requireNonNull(classifier, "classifier must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        return Collectors.groupingBy(classifier, LinkedHashMap::new, Collectors.minBy(comparator));
    }

    public static <T, K1, K2, A, D> Collector<T, ?, Map<K1, Map<K2, D>>> groupingByTwo(Function<? super T, ? extends K1> firstClassifier, Function<? super T, ? extends K2> secondClassifier, Collector<? super T, A, D> downstream) {
        Objects.requireNonNull(firstClassifier, "firstClassifier must not be null");
        Objects.requireNonNull(secondClassifier, "secondClassifier must not be null");
        Objects.requireNonNull(downstream, "downstream must not be null");
        return Collectors.groupingBy(firstClassifier, LinkedHashMap::new,
                Collectors.groupingBy(secondClassifier, LinkedHashMap::new, downstream));
    }

    public static <T, K> Collector<T, ?, List<T>> distinctBy(Function<? super T, ? extends K> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        Collector<T, ?, Map<K, T>> toMap = Collectors.toMap(keyExtractor, Function.identity(),
                (first, second) -> first, LinkedHashMap::new);
        return Collectors.collectingAndThen(toMap, map -> new ArrayList<T>(map.values()));
    }

    public static <T> Collector<T, ?, String> joiningBy(Function<? super T, String> mapper, String delimiter) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return Collectors.mapping(mapper, Collectors.joining(delimiter == null ? "" : delimiter));
    }

    public static <T, K> Map<K, Long> countBy(Collection<T> source, Function<? super T, ? extends K> classifier) {
        return isBlank(source) ? Collections.<K, Long>emptyMap() : source.stream().collect(countingBy(classifier));
    }

    public static <T, K> Map<K, Integer> sumIntBy(Collection<T> source, Function<? super T, ? extends K> classifier, ToIntFunction<? super T> valueMapper) {
        return isBlank(source) ? Collections.<K, Integer>emptyMap() : source.stream().collect(summingIntBy(classifier, valueMapper));
    }

    public static <T, K> Map<K, Long> sumLongBy(Collection<T> source, Function<? super T, ? extends K> classifier, ToLongFunction<? super T> valueMapper) {
        return isBlank(source) ? Collections.<K, Long>emptyMap() : source.stream().collect(summingLongBy(classifier, valueMapper));
    }

    public static <T, K> Map<K, Double> sumDoubleBy(Collection<T> source, Function<? super T, ? extends K> classifier, ToDoubleFunction<? super T> valueMapper) {
        return isBlank(source) ? Collections.<K, Double>emptyMap() : source.stream().collect(summingDoubleBy(classifier, valueMapper));
    }

    public static <T, K> Map<K, Double> avgBy(Collection<T> source, Function<? super T, ? extends K> classifier, ToDoubleFunction<? super T> valueMapper) {
        return isBlank(source) ? Collections.<K, Double>emptyMap() : source.stream().collect(averagingBy(classifier, valueMapper));
    }

    public static <T, K> Map<K, T> maxValueBy(Collection<T> source, Function<? super T, ? extends K> classifier, java.util.Comparator<? super T> comparator) {
        if (isBlank(source)) {
            return Collections.emptyMap();
        }
        Map<K, Optional<T>> grouped = source.stream().collect(maxBy(classifier, comparator));
        Map<K, T> result = new LinkedHashMap<K, T>();
        grouped.forEach((key, value) -> {
            if (value.isPresent()) {
                result.put(key, value.get());
            }
        });
        return result;
    }

    public static <T, K> Map<K, T> minValueBy(Collection<T> source, Function<? super T, ? extends K> classifier, java.util.Comparator<? super T> comparator) {
        if (isBlank(source)) {
            return Collections.emptyMap();
        }
        Map<K, Optional<T>> grouped = source.stream().collect(minBy(classifier, comparator));
        Map<K, T> result = new LinkedHashMap<K, T>();
        grouped.forEach((key, value) -> {
            if (value.isPresent()) {
                result.put(key, value.get());
            }
        });
        return result;
    }

    public static <T, K> List<T> distinct(Collection<T> source, Function<? super T, ? extends K> keyExtractor) {
        return isBlank(source) ? Collections.<T>emptyList() : source.stream().collect(distinctBy(keyExtractor));
    }

    public static <T> String join(Collection<T> source, Function<? super T, String> mapper, String delimiter) {
        return isBlank(source) ? "" : source.stream().collect(joiningBy(mapper, delimiter));
    }
}
