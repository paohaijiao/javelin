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
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class JStreamUtils {

    private JStreamUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    public static <T> Stream<T> stream(Collection<T> source) {
        return source == null ? Stream.<T>empty() : source.stream();
    }

    public static <T> Stream<T> parallelStream(Collection<T> source) {
        return source == null ? Stream.<T>empty() : source.parallelStream();
    }

    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> Stream<T> of(T... values) {
        return values == null ? Stream.<T>empty() : Arrays.stream(values);
    }

    public static <T> Stream<T> iterate(T seed, UnaryOperator<T> step, long limit) {
        Objects.requireNonNull(step, "step must not be null");
        return Stream.iterate(seed, step).limit(Math.max(0, limit));
    }

    public static <T> Stream<T> generate(Supplier<T> supplier, long limit) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        return Stream.generate(supplier).limit(Math.max(0, limit));
    }

    @SafeVarargs
    public static <T> Stream<T> concat(Stream<T>... streams) {
        if (streams == null || streams.length == 0) {
            return Stream.empty();
        }
        Stream<T> result = Stream.empty();
        for (Stream<T> item : streams) {
            if (item != null) {
                result = Stream.concat(result, item);
            }
        }
        return result;
    }
    public static <T> Stream<T> filter(Stream<T> source, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return stream(source).filter(predicate);
    }

    public static <T, R> Stream<R> map(Stream<T> source, Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).map(mapper);
    }

    public static <T, R> Stream<R> flatMap(Stream<T> source, Function<? super T, ? extends Stream<? extends R>> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).flatMap(mapper);
    }

    public static <T extends Comparable<? super T>> Stream<T> sorted(Stream<T> source) {
        return stream(source).sorted();
    }

    public static <T> Stream<T> sorted(Stream<T> source, Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        return stream(source).sorted(comparator);
    }

    public static <T, K> Stream<T> distinctBy(Stream<T> source, Function<? super T, ? extends K> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        Set<K> seen = Collections.newSetFromMap(new ConcurrentHashMap<K, Boolean>());
        return stream(source).filter(item -> seen.add(keyExtractor.apply(item)));
    }

    public static <T> Stream<T> skip(Stream<T> source, long n) {
        return stream(source).skip(Math.max(0, n));
    }

    public static <T> Stream<T> limit(Stream<T> source, long maxSize) {
        return stream(source).limit(Math.max(0, maxSize));
    }

    public static <T> Stream<T> peek(Stream<T> source, Consumer<? super T> action) {
        Objects.requireNonNull(action, "action must not be null");
        return stream(source).peek(action);
    }

    public static <T> Stream<T> parallel(Stream<T> source) {
        return stream(source).parallel();
    }

    public static <T> Stream<T> sequential(Stream<T> source) {
        return stream(source).sequential();
    }


    public static <T> Optional<T> reduce(Stream<T> source, BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator, "accumulator must not be null");
        return stream(source).reduce(accumulator);
    }

    public static <T> T reduce(Stream<T> source, T identity, BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator, "accumulator must not be null");
        return stream(source).reduce(identity, accumulator);
    }

    public static <T, R> R mapReduce(Stream<T> source, Function<? super T, ? extends R> mapper, R identity, BinaryOperator<R> accumulator) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        Objects.requireNonNull(accumulator, "accumulator must not be null");
        return stream(source).<R>map(mapper).reduce(identity, accumulator);
    }

    public static <T, A, R> R collect(Stream<T> source, Collector<? super T, A, R> collector) {
        Objects.requireNonNull(collector, "collector must not be null");
        return stream(source).collect(collector);
    }

    public static <T> List<T> toList(Stream<T> source) {
        return stream(source).collect(Collectors.toList());
    }

    public static <T> Set<T> toSet(Stream<T> source) {
        return stream(source).collect(Collectors.toSet());
    }

    public static <T, K, V> java.util.Map<K, V> toMap(Stream<T> source, Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends V> valueMapper) {
        return collect(source, Collectors.toMap(keyMapper, valueMapper, (first, second) -> second));
    }

    public static <T> int sumInt(Stream<T> source, ToIntFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).mapToInt(mapper).sum();
    }

    public static <T> long sumLong(Stream<T> source, ToLongFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).mapToLong(mapper).sum();
    }

    public static <T> double sumDouble(Stream<T> source, ToDoubleFunction<? super T> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).mapToDouble(mapper).sum();
    }

    public static <T> double sum(Stream<T> source, Function<? super T, ? extends Number> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).map(mapper).mapToDouble(JStreamUtils::numberValue).sum();
    }

    public static <T> double sum(Collection<T> source, Function<? super T, ? extends Number> mapper) {
        return sum(stream(source), mapper);
    }

    public static <T> double avg(Stream<T> source, Function<? super T, ? extends Number> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).map(mapper).mapToDouble(JStreamUtils::numberValue).average().orElse(0D);
    }

    public static <T> double avg(Collection<T> source, Function<? super T, ? extends Number> mapper) {
        return avg(stream(source), mapper);
    }

    public static <T, U extends Comparable<? super U>> Optional<T> maxBy(Stream<T> source, Function<? super T, ? extends U> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return stream(source).max(Comparator.<T, U>comparing(keyExtractor));
    }

    public static <T, U extends Comparable<? super U>> Optional<T> maxBy(Collection<T> source, Function<? super T, ? extends U> keyExtractor) {
        return maxBy(stream(source), keyExtractor);
    }

    public static <T, U extends Comparable<? super U>> Optional<T> minBy(Stream<T> source, Function<? super T, ? extends U> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return stream(source).min(Comparator.<T, U>comparing(keyExtractor));
    }

    public static <T, U extends Comparable<? super U>> Optional<T> minBy(Collection<T> source, Function<? super T, ? extends U> keyExtractor) {
        return minBy(stream(source), keyExtractor);
    }

    public static <T, R> R compute(Stream<T> source, Function<? super T, ? extends R> mapper, R identity, BinaryOperator<R> accumulator) {
        return mapReduce(source, mapper, identity, accumulator);
    }

    public static <T, R> R compute(Collection<T> source, Function<? super T, ? extends R> mapper, R identity, BinaryOperator<R> accumulator) {
        return compute(stream(source), mapper, identity, accumulator);
    }

    private static double numberValue(Number value) {
        return value == null ? 0D : value.doubleValue();
    }

    public static <T> String join(Stream<T> source, Function<? super T, String> mapper, String delimiter) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return stream(source).map(mapper).collect(Collectors.joining(delimiter == null ? "" : delimiter));
    }

    public static <T> long count(Stream<T> source, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return stream(source).filter(predicate).count();
    }

    public static <T> boolean anyMatch(Stream<T> source, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return stream(source).anyMatch(predicate);
    }

    public static <T> boolean allMatch(Stream<T> source, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return stream(source).allMatch(predicate);
    }

    public static <T> boolean noneMatch(Stream<T> source, Predicate<? super T> predicate) {
        return !anyMatch(source, predicate);
    }

    public static <T> Optional<T> findFirst(Stream<T> source) {
        return stream(source).findFirst();
    }

    public static <T> Optional<T> findAny(Stream<T> source) {
        return stream(source).findAny();
    }

    public static <T> void forEach(Stream<T> source, Consumer<? super T> action) {
        Objects.requireNonNull(action, "action must not be null");
        stream(source).forEach(action);
    }

    public static <T> void parallelForEach(Stream<T> source, Consumer<? super T> action) {
        Objects.requireNonNull(action, "action must not be null");
        stream(source).parallel().forEach(action);
    }

    @SuppressWarnings("unchecked")
    public static <T, R> R pipe(T value, List<Function<?, ?>> functions) {
        Object result = value;
        if (functions != null) {
            for (Function<?, ?> function : functions) {
                if (function != null) {
                    result = ((Function<Object, Object>) function).apply(result);
                }
            }
        }
        return (R) result;
    }

    private static <T> Stream<T> stream(Stream<T> source) {
        return source == null ? Stream.<T>empty() : source;
    }
}
