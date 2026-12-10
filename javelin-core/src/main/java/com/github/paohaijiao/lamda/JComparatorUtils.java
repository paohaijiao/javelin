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

public final class JComparatorUtils {

    private JComparatorUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    private static <T> boolean isBlank(Collection<T> source) {
        return source == null || source.isEmpty();
    }

    public static <T, U extends Comparable<? super U>> Comparator<T> by(Function<? super T, ? extends U> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return Comparator.<T, U>comparing(keyExtractor);
    }

    public static <T, U extends Comparable<? super U>> Comparator<T> byDesc(Function<? super T, ? extends U> keyExtractor) {
        Comparator<T> asc = by(keyExtractor);
        return (left, right) -> asc.compare(right, left);
    }

    public static <T> Comparator<T> byInt(ToIntFunction<? super T> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return Comparator.comparingInt(keyExtractor);
    }

    public static <T> Comparator<T> byLong(ToLongFunction<? super T> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return Comparator.comparingLong(keyExtractor);
    }

    public static <T> Comparator<T> byDouble(ToDoubleFunction<? super T> keyExtractor) {
        Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        return Comparator.comparingDouble(keyExtractor);
    }

    @SafeVarargs
    public static <T> Comparator<T> chain(Comparator<? super T> first, Comparator<? super T>... others) {
        Objects.requireNonNull(first, "first must not be null");
        Comparator<T> result = (left, right) -> first.compare(left, right);
        if (others != null) {
            for (Comparator<? super T> next : others) {
                if (next != null) {
                    result = result.thenComparing((left, right) -> next.compare(left, right));
                }
            }
        }
        return result;
    }

    public static <T> Comparator<T> nullsFirst(Comparator<? super T> comparator) {
        return Comparator.nullsFirst(comparator);
    }

    public static <T> Comparator<T> nullsLast(Comparator<? super T> comparator) {
        return Comparator.nullsLast(comparator);
    }

    public static <T> Comparator<T> reversed(Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        return (left, right) -> comparator.compare(right, left);
    }

    public static <T extends Comparable<? super T>> Comparator<T> naturalOrder() {
        return Comparator.naturalOrder();
    }

    public static <T extends Comparable<? super T>> Comparator<T> reverseOrder() {
        return Comparator.reverseOrder();
    }

    @SuppressWarnings("unchecked")
    private static <T> Comparator<T> naturalComparator() {
        return (Comparator<T>) Comparator.naturalOrder();
    }

    public static <T> List<T> sort(Collection<T> source, Comparator<? super T> comparator) {
        if (isBlank(source)) {
            return Collections.emptyList();
        }
        List<T> copy = new ArrayList<T>(source);
        copy.sort(comparator == null ? naturalComparator() : comparator);
        return copy;
    }

    public static <T> T max(Collection<T> source, Comparator<? super T> comparator) {
        if (isBlank(source)) {
            return null;
        }
        return Collections.max(source, comparator);
    }

    public static <T> T min(Collection<T> source, Comparator<? super T> comparator) {
        if (isBlank(source)) {
            return null;
        }
        return Collections.min(source, comparator);
    }
}
