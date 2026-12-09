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

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class JLambdaFunction {

    private JLambdaFunction() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    public static <T, R> Function<T, R> safe(Function<? super T, ? extends R> mapper, R defaultValue) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return value -> {
            if (value == null) {
                return defaultValue;
            }
            try {
                R result = mapper.apply(value);
                return result == null ? defaultValue : result;
            } catch (RuntimeException e) {
                return defaultValue;
            }
        };
    }

    public static <T, R> Function<T, Optional<R>> optional(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return value -> Optional.ofNullable(value).map(mapper);
    }

    public static <T, R> Function<T, R> ifElse(Predicate<? super T> predicate, Function<? super T, ? extends R> whenTrue, Function<? super T, ? extends R> whenFalse) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        Objects.requireNonNull(whenTrue, "whenTrue must not be null");
        Objects.requireNonNull(whenFalse, "whenFalse must not be null");
        return value -> predicate.test(value) ? whenTrue.apply(value) : whenFalse.apply(value);
    }

    public static <T> Predicate<T> not(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return value -> !predicate.test(value);
    }

    public static <T, R> Function<T, R> andThen(List<Function<?, ?>> functions) {
        Function<Object, Object> result = Function.identity();
        if (functions != null) {
            for (Function<?, ?> function : functions) {
                if (function != null) {
                    result = result.andThen((Function<Object, Object>) function);
                }
            }
        }
        return (Function<T, R>) result;
    }
    
    public static <T, R> Function<T, R> compose(List<Function<?, ?>> functions) {
        Function<Object, Object> result = Function.identity();
        if (functions != null) {
            for (Function<?, ?> function : functions) {
                if (function != null) {
                    result = result.compose((Function<Object, Object>) function);
                }
            }
        }
        return (Function<T, R>) result;
    }

    public static <T, R> Function<T, R> constant(R value) {
        return ignored -> value;
    }

    @SafeVarargs
    public static <T> T firstNonNull(Supplier<T>... suppliers) {
        if (suppliers == null) {
            return null;
        }
        for (Supplier<T> supplier : suppliers) {
            if (supplier == null) {
                continue;
            }
            T value = supplier.get();
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    // key 不允许为 null
    public static <T, R> Function<T, R> memoize(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        ConcurrentHashMap<T, Optional<R>> cache = new ConcurrentHashMap<T, Optional<R>>();
        return key -> {
            Objects.requireNonNull(key, "key must not be null");
            return cache.computeIfAbsent(key, k -> Optional.ofNullable(mapper.apply(k))).orElse(null);
        };
    }
}
