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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.*;

/** Behavior toolkit that wraps high-frequency backend patterns (validation, masking, strategy, around, retry, resource handling) as reusable functional building blocks. JDK 8 only; every interface has a single abstract method and required arguments are null-checked. */
public final class JLambdaKit {

    private JLambdaKit() {
        throw new UnsupportedOperationException("utility class must not be instantiated");
    }

    private static RuntimeException wrapThrowable(Throwable e) {
        return e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
    }

    /** Creates a branch builder for the given value. */
    public static <T, R> When<T, R> when(T value) {
        return new When<T, R>(value);
    }

    /** Iterates a collection with element indexes. */
    public static <T> void forEachIndexed(Collection<? extends T> source, IndexedConsumer<? super T> action) {
        Objects.requireNonNull(action, "action must not be null");
        if (source == null || source.isEmpty()) {
            return;
        }
        int index = 0;
        for (T item : source) {
            action.accept(item, index++);
        }
    }

    /** Wraps a Function with a clearable result cache; cache keys must not be null. */
    public static <T, R> MemoizedFunction<T, R> memoize(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        return new MemoizedFunction<T, R>(mapper);
    }

    /** Opens a resource, runs a value-returning action, and always closes the resource. */
    public static <T, R> R using(ResourceProvider<T> provider, ThrowingFunction<? super T, ? extends R> action, ResourceCloser<? super T> closer) {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(action, "action must not be null");
        T resource;
        try {
            resource = provider.get();
        } catch (Exception e) {
            throw wrapThrowable(e);
        }
        Throwable primary = null;
        R result = null;
        try {
            result = action.apply(resource);
        } catch (Throwable e) {
            primary = e;
        }
        if (resource != null && closer != null) {
            try {
                closer.close(resource);
            } catch (Throwable e) {
                if (primary == null) {
                    primary = e;
                } else if (primary != e) {
                    primary.addSuppressed(e);
                }
            }
        }
        if (primary != null) {
            throw wrapThrowable(primary);
        }
        return result;
    }

    /** Opens a resource, runs a void action, and always closes the resource. */
    public static <T> void using(ResourceProvider<T> provider, ThrowingConsumer<? super T> action, ResourceCloser<? super T> closer) {
        Objects.requireNonNull(provider, "provider must not be null");
        Objects.requireNonNull(action, "action must not be null");
        using(provider, res -> {
            action.accept(res);
            return null;
        }, closer);
    }

    /** Around execution: calls before, body, after and error hooks in order. */
    public static <T, R> R around(T ctx, AroundAction<T, R> action) {
        Objects.requireNonNull(action, "action must not be null");
        action.before(ctx);
        try {
            R result = action.call(ctx);
            action.after(ctx, result);
            return result;
        } catch (Throwable e) {
            action.onError(ctx, e);
            throw wrapThrowable(e);
        }
    }

    /** Around execution expressed as four lambdas, useful for logging and timing. */
    public static <T, R> R around(T ctx, Strategy<T, R> body, Consumer<? super T> before, BiConsumer<? super T, ? super R> after, BiConsumer<? super T, ? super Throwable> onError) {
        Objects.requireNonNull(body, "body must not be null");
        if (before != null) {
            before.accept(ctx);
        }
        try {
            R result = body.apply(ctx);
            if (after != null) {
                after.accept(ctx, result);
            }
            return result;
        } catch (Throwable e) {
            if (onError != null) {
                onError.accept(ctx, e);
            }
            throw wrapThrowable(e);
        }
    }

    /** Consumes batches until an empty batch is returned; returns the element count. */
    public static <T> int batchConsume(BatchSupplier<T> supplier, Consumer<? super T> consumer) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        Objects.requireNonNull(consumer, "consumer must not be null");
        int total = 0;
        while (true) {
            List<T> batch = supplier.nextBatch();
            if (batch == null || batch.isEmpty()) {
                break;
            }
            for (T item : batch) {
                consumer.accept(item);
                total++;
            }
        }
        return total;
    }

    /** Consumes batches as whole lists until empty; returns the batch count. */
    public static <T> int batchConsumeByBatch(BatchSupplier<T> supplier, Consumer<? super List<T>> batchConsumer) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        Objects.requireNonNull(batchConsumer, "batchConsumer must not be null");
        int batches = 0;
        while (true) {
            List<T> batch = supplier.nextBatch();
            if (batch == null || batch.isEmpty()) {
                break;
            }
            batchConsumer.accept(batch);
            batches++;
        }
        return batches;
    }

    /** AND of predicates, skipping nulls; an all-null set yields always true. */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> Predicate<T> and(Predicate<? super T>... predicates) {
        final List<Predicate<? super T>> list = compact(predicates);
        if (list.isEmpty()) {
            return ignored -> true;
        }
        return value -> {
            for (Predicate<? super T> predicate : list) {
                if (!predicate.test(value)) {
                    return false;
                }
            }
            return true;
        };
    }

    /** OR of predicates, skipping nulls; an all-null set yields always false. */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> Predicate<T> or(Predicate<? super T>... predicates) {
        final List<Predicate<? super T>> list = compact(predicates);
        if (list.isEmpty()) {
            return ignored -> false;
        }
        return value -> {
            for (Predicate<? super T> predicate : list) {
                if (predicate.test(value)) {
                    return true;
                }
            }
            return false;
        };
    }

    /** Negates a predicate; a null predicate yields always true. */
    public static <T> Predicate<T> negate(Predicate<? super T> predicate) {
        return predicate == null ? ignored -> true : value -> !predicate.test(value);
    }

    /** Chains consumers into one sequential consumer, skipping null entries. */
    @SafeVarargs
    @SuppressWarnings("varargs")
    public static <T> Consumer<T> chain(Consumer<? super T>... consumers) {
        final List<Consumer<? super T>> list = new ArrayList<Consumer<? super T>>();
        if (consumers != null) {
            Collections.addAll(list, consumers);
        }
        list.removeAll(Collections.singleton(null));
        return value -> {
            for (Consumer<? super T> consumer : list) {
                consumer.accept(value);
            }
        };
    }

    /** Lazy evaluation via double-checked locking; initializes once and allows null results. */
    public static <T> Supplier<T> lazy(Supplier<? extends T> supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        return new Supplier<T>() {
            private volatile boolean initialized;
            private T value;
            @Override
            public T get() {
                if (!initialized) {
                    synchronized (this) {
                        if (!initialized) {
                            value = supplier.get();
                            initialized = true;
                        }
                    }
                }
                return value;
            }
        };
    }

    /** Idempotent Runnable that executes the action only once. */
    public static Runnable runOnce(Runnable action) {
        Objects.requireNonNull(action, "action must not be null");
        AtomicBoolean executed = new AtomicBoolean(false);
        return () -> {
            if (executed.compareAndSet(false, true)) {
                action.run();
            }
        };
    }

    /** Runs an action silently, swallowing all exceptions. */
    public static void safeRun(Runnable action) {
        safeRun(action, null);
    }


    /** Runs an action silently and passes exceptions to an optional callback. */
    public static void safeRun(Runnable action, Consumer<Throwable> onError) {
        if (action == null) {
            return;
        }
        try {
            action.run();
        } catch (Throwable e) {
            if (onError != null) {
                safeRun(() -> onError.accept(e));
            }
        }
    }

    /** Retries a void action with a fixed interval in milliseconds. */
    public static void retry(int maxAttempts, long intervalMillis, Runnable action) {
        retry(maxAttempts, intervalMillis, null, action);
    }

    /** Retries a void action only when retryOn accepts the exception. */
    public static void retry(int maxAttempts, long intervalMillis, Predicate<Throwable> retryOn, Runnable action) {
        Objects.requireNonNull(action, "action must not be null");
        int attempts = Math.max(1, maxAttempts);
        for (int i = 1; ; i++) {
            try {
                action.run();
                return;
            } catch (Throwable e) {
                if (i >= attempts || !shouldRetry(retryOn, e)) {
                    throw wrapThrowable(e);
                }
                sleep(intervalMillis);
            }
        }
    }

    /** Retries a value-returning action with a fixed interval in milliseconds. */
    public static <T> T retry(int maxAttempts, long intervalMillis, Supplier<T> action) {
        return retry(maxAttempts, intervalMillis, null, action);
    }

    /** Retries a value-returning action only when retryOn accepts the exception. */
    public static <T> T retry(int maxAttempts, long intervalMillis, Predicate<Throwable> retryOn, Supplier<T> action) {
        Objects.requireNonNull(action, "action must not be null");
        int attempts = Math.max(1, maxAttempts);
        for (int i = 1; ; i++) {
            try {
                return action.get();
            } catch (Throwable e) {
                if (i >= attempts || !shouldRetry(retryOn, e)) {
                    throw wrapThrowable(e);
                }
                sleep(intervalMillis);
            }
        }
    }

    /** Measures a void action and returns elapsed milliseconds. */
    public static long cost(Runnable action) {
        Objects.requireNonNull(action, "action must not be null");
        long start = System.nanoTime();
        action.run();
        return (System.nanoTime() - start) / 1000000L;
    }

    /** Measures a value-returning action and returns a Pair of result and milliseconds. */
    public static <T> Pair<T, Long> cost(Supplier<T> action) {
        Objects.requireNonNull(action, "action must not be null");
        long start = System.nanoTime();
        T result = action.get();
        return Pair.of(result, (System.nanoTime() - start) / 1000000L);
    }

    /** Returns the first non-null value from suppliers, or null if all yield null. */
    @SafeVarargs
    public static <T> T firstNonNull(Supplier<? extends T>... suppliers) {
        if (suppliers == null) {
            return null;
        }
        for (Supplier<? extends T> supplier : suppliers) {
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
    private static <T> List<Predicate<? super T>> compact(Predicate<? super T>[] predicates) {
        List<Predicate<? super T>> list = new ArrayList<Predicate<? super T>>();
        if (predicates != null) {
            Collections.addAll(list, predicates);
        }
        list.removeAll(Collections.singleton(null));
        return list;
    }

    private static boolean shouldRetry(Predicate<Throwable> retryOn, Throwable e) {
        return retryOn == null || safeTest(retryOn, e);
    }

    private static boolean safeTest(Predicate<Throwable> predicate, Throwable e) {
        try {
            return predicate.test(e);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static void sleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw wrapThrowable(e);
        }
    }

    /** Consumer that also receives the element index. */
    @FunctionalInterface
    public interface IndexedConsumer<T> {
        /** Handles an element and its index. */
        void accept(T item, int index);
    }

    /** Validator returning a structured result instead of a boolean. */
    @FunctionalInterface
    public interface Validator<T> {
        /** Validates the target object. */
        ValidationResult validate(T t);
    }

    /** Masking or filtering converter. */
    @FunctionalInterface
    public interface Masker<T> {
        /** Masks the raw data. */
        T mask(T raw);
    }

    /** Strategy that computes a result from the context. */
    @FunctionalInterface
    public interface Strategy<T, R> {
        /** Executes the strategy. */
        R apply(T ctx);
    }

    /** Around action: the body is a lambda and before/after/onError are default hooks; only call is abstract so it stays a functional interface. */
    @FunctionalInterface
    public interface AroundAction<T, R> {
        /** Executes the body. */
        R call(T ctx) throws Exception;

        /** Before hook. */
        default void before(T ctx) {
        }

        /** After hook. */
        default void after(T ctx, R result) {
        }

        /** Error hook. */
        default void onError(T ctx, Throwable error) {
        }
    }

    /** Batch source; returning an empty list signals the end. */
    @FunctionalInterface
    public interface BatchSupplier<T> {
        /** Fetches the next batch. */
        List<T> nextBatch();
    }

    /** Resource provider, the counterpart of try-with-resources declaration. */
    @FunctionalInterface
    public interface ResourceProvider<T> {
        /** Opens the resource. */
        T get() throws Exception;
    }

    /** Resource close action. */
    @FunctionalInterface
    public interface ResourceCloser<T> {
        /** Closes the resource. */
        void close(T res) throws Exception;
    }

    /** Converter with an optional context-aware overload. */
    @FunctionalInterface
    public interface Mapper<T, R> {
        /** Converts the source object. */
        R map(T source);

        /** Context-aware conversion; ignores context by default. */
        default R map(T source, Map<String, Object> context) {
            return map(source);
        }
    }

    /** Function that may throw checked exceptions; wrap() converts to a JDK Function and preserves the cause. */
    @FunctionalInterface
    public interface ThrowingFunction<T, R> {
        /** Function body that may throw an exception. */
        R apply(T t) throws Exception;

        /** Wraps as a JDK Function. */
        default Function<T, R> wrap() {
            return t -> {
                try {
                    return apply(t);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** Consumer that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingConsumer<T> {
        /** Consumer body that may throw an exception. */
        void accept(T t) throws Exception;

        /** Wraps as a JDK Consumer. */
        default Consumer<T> wrap() {
            return t -> {
                try {
                    accept(t);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** Supplier that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingSupplier<T> {
        /** Supplier body that may throw an exception. */
        T get() throws Exception;

        /** Wraps as a JDK Supplier. */
        default Supplier<T> wrap() {
            return () -> {
                try {
                    return get();
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** Predicate that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingPredicate<T> {
        /** Predicate body that may throw an exception. */
        boolean test(T t) throws Exception;

        /** Wraps as a JDK Predicate. */
        default Predicate<T> wrap() {
            return t -> {
                try {
                    return test(t);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** BiFunction that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingBiFunction<T, U, R> {
        /** BiFunction body that may throw an exception. */
        R apply(T t, U u) throws Exception;

        /** Wraps as a JDK BiFunction. */
        default BiFunction<T, U, R> wrap() {
            return (t, u) -> {
                try {
                    return apply(t, u);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** BiConsumer that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingBiConsumer<T, U> {
        /** BiConsumer body that may throw an exception. */
        void accept(T t, U u) throws Exception;

        /** Wraps as a JDK BiConsumer. */
        default BiConsumer<T, U> wrap() {
            return (t, u) -> {
                try {
                    accept(t, u);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** BiPredicate that may throw checked exceptions. */
    @FunctionalInterface
    public interface ThrowingBiPredicate<T, U> {
        /** BiPredicate body that may throw an exception. */
        boolean test(T t, U u) throws Exception;

        /** Wraps as a JDK BiPredicate. */
        default BiPredicate<T, U> wrap() {
            return (t, u) -> {
                try {
                    return test(t, u);
                } catch (Exception e) {
                    throw wrapThrowable(e);
                }
            };
        }
    }

    /** Validation outcome carrying a flag and an error message. */
    public static final class ValidationResult {

        private final boolean valid;

        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        /** Creates a passing validation result. */
        public static ValidationResult valid() {
            return new ValidationResult(true, null);
        }

        /** Creates a failing validation result. */
        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message);
        }

        /** Whether validation passed. */
        public boolean isValid() {
            return valid;
        }

        /** Error message. */
        public String getMessage() {
            return message;
        }

        /** Error message, short form of getMessage. */
        public String message() {
            return message;
        }

        @Override
        public String toString() {
            return valid ? "VALID" : "INVALID(" + message + ")";
        }
    }

    /** Success or failure wrapper used for business branching without exceptions. */
    public static final class Result<T> {

        private final boolean success;

        private final T value;

        private final String error;

        private Result(boolean success, T value, String error) {
            this.success = success;
            this.value = value;
            this.error = error;
        }

        /** Creates a success result. */
        public static <T> Result<T> ok(T value) {
            return new Result<T>(true, value, null);
        }

        /** Creates a failure result. */
        public static <T> Result<T> fail(String error) {
            return new Result<T>(false, null, error);
        }

        /** Creates a failure result from an exception message. */
        public static <T> Result<T> fail(Throwable e) {
            return new Result<T>(false, null, e == null ? null : e.getMessage());
        }

        /** Whether the result is successful. */
        public boolean isSuccess() {
            return success;
        }

        /** Whether the result is a failure. */
        public boolean isFailure() {
            return !success;
        }

        /** Value on success, null on failure. */
        public T getValue() {
            return value;
        }

        /** Error message on failure, null on success. */
        public String getError() {
            return error;
        }

        /** Returns the value or a fallback when failed. */
        public T orElse(T other) {
            return success ? value : other;
        }

        /** Maps the value on success; propagates the error otherwise. */
        public <U> Result<U> map(Function<? super T, ? extends U> mapper) {
            Objects.requireNonNull(mapper, "mapper must not be null");
            return success ? Result.ok(mapper.apply(value)) : Result.<U>fail(error);
        }

        /** Flat-maps the value on success; propagates the error otherwise. */
        public <U> Result<U> flatMap(Function<? super T, ? extends Result<U>> mapper) {
            Objects.requireNonNull(mapper, "mapper must not be null");
            return success ? mapper.apply(value) : Result.<U>fail(error);
        }

        /** Runs a callback on success. */
        public Result<T> onSuccess(Consumer<? super T> action) {
            Objects.requireNonNull(action, "action must not be null");
            if (success) {
                action.accept(value);
            }
            return this;
        }

        /** Runs a callback on failure. */
        public Result<T> onFailure(Consumer<? super String> action) {
            Objects.requireNonNull(action, "action must not be null");
            if (!success) {
                action.accept(error);
            }
            return this;
        }

        @Override
        public String toString() {
            return success ? "OK(" + value + ")" : "FAIL(" + error + ")";
        }
    }

    /** Pair container, the Java 8 substitute for a record. */
    public static final class Pair<A, B> {
        private final A left;
        private final B right;

        private Pair(A left, B right) {
            this.left = left;
            this.right = right;
        }

        /** Creates a pair. */
        public static <A, B> Pair<A, B> of(A left, B right) {
            return new Pair<A, B>(left, right);
        }

        /** Left value. */
        public A getLeft() {
            return left;
        }

        /** Right value. */
        public B getRight() {
            return right;
        }

        @Override
        public String toString() {
            return "(" + left + ", " + right + ")";
        }
    }

    /** Function wrapper with a clearable cache. */
    public static final class MemoizedFunction<T, R> implements Function<T, R> {
        private final Function<? super T, ? extends R> mapper;
        private final ConcurrentHashMap<T, Optional<R>> cache = new ConcurrentHashMap<T, Optional<R>>();

        private MemoizedFunction(Function<? super T, ? extends R> mapper) {
            this.mapper = mapper;
        }

        @Override
        public R apply(T t) {
            Objects.requireNonNull(t, "cache key must not be null");
            return cache.computeIfAbsent(t, key -> Optional.ofNullable(mapper.apply(key))).orElse(null);
        }

        /** Clears the cache. */
        public void clear() {
            cache.clear();
        }

        /** Number of cached entries. */
        public int size() {
            return cache.size();
        }
    }

    /** Branch builder: append when rules and finish with otherwise. */
    public static final class When<T, R> {

        private final T value;

        private final List<Map.Entry<Predicate<? super T>, Function<? super T, ? extends R>>> rules = new ArrayList<Map.Entry<Predicate<? super T>, Function<? super T, ? extends R>>>();

        private When(T value) {
            this.value = value;
        }

        /** Appends a matching rule. */
        public When<T, R> when(Predicate<? super T> predicate, Function<? super T, ? extends R> mapper) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Objects.requireNonNull(mapper, "mapper must not be null");
            rules.add(new java.util.AbstractMap.SimpleEntry<Predicate<? super T>, Function<? super T, ? extends R>>(predicate, mapper));
            return this;
        }

        /** Evaluates with a function as the default branch. */
        public R otherwise(Function<? super T, ? extends R> fallback) {
            Objects.requireNonNull(fallback, "fallback must not be null");
            for (Map.Entry<Predicate<? super T>, Function<? super T, ? extends R>> rule : rules) {
                if (rule.getKey().test(value)) {
                    return rule.getValue().apply(value);
                }
            }
            return fallback.apply(value);
        }

        /** Evaluates with a constant as the default branch. */
        public R otherwise(R defaultValue) {
            return otherwise(ignored -> defaultValue);
        }

        /** Returns the matched value as an Optional when no default branch applies. */
        public Optional<R> get() {
            for (Map.Entry<Predicate<? super T>, Function<? super T, ? extends R>> rule : rules) {
                if (rule.getKey().test(value)) {
                    return Optional.ofNullable(rule.getValue().apply(value));
                }
            }
            return Optional.empty();
        }
    }

    /** Strategy router keyed by string, with a default strategy and override lookup. */
    public static final class StrategyRouter<T, R> {

        private final Map<String, Strategy<T, R>> strategies = new ConcurrentHashMap<String, Strategy<T, R>>();

        private volatile Strategy<T, R> defaultStrategy;

        /** Registers or replaces the strategy for a key. */
        public StrategyRouter<T, R> register(String key, Strategy<T, R> strategy) {
            Objects.requireNonNull(key, "key must not be null");
            Objects.requireNonNull(strategy, "strategy must not be null");
            strategies.put(key, strategy);
            return this;
        }

        /** Sets the fallback strategy. */
        public StrategyRouter<T, R> defaultStrategy(Strategy<T, R> strategy) {
            Objects.requireNonNull(strategy, "strategy must not be null");
            this.defaultStrategy = strategy;
            return this;
        }

        /** Whether a key has an explicit strategy override. */
        public boolean contains(String key) {
            return key != null && strategies.containsKey(key);
        }

        /** Looks up only explicitly registered strategies. */
        public Optional<Strategy<T, R>> find(String key) {
            return key == null ? Optional.empty() : Optional.ofNullable(strategies.get(key));
        }

        /** Returns the effective strategy: explicit override first, then fallback. */
        public Strategy<T, R> get(String key) {
            Strategy<T, R> strategy = key == null ? null : strategies.get(key);
            return strategy != null ? strategy : defaultStrategy;
        }

        /** Executes the strategy for a key; throws when none is found. */
        public R execute(String key, T ctx) {
            Strategy<T, R> strategy = get(key);
            if (strategy == null) {
                throw new IllegalStateException("no strategy for key: " + key);
            }
            return strategy.apply(ctx);
        }
    }

    /** Converter chain: the first mapper returning a non-null result wins. */
    public static final class MapperChain<T, R> {
        private final List<Mapper<T, R>> mappers = new ArrayList<Mapper<T, R>>();

        /** Appends a converter. */
        public MapperChain<T, R> add(Mapper<T, R> mapper) {
            Objects.requireNonNull(mapper, "mapper must not be null");
            mappers.add(mapper);
            return this;
        }

        /** Tries each converter and returns the first non-null result, or null. */
        public R map(T source) {
            for (Mapper<T, R> mapper : mappers) {
                try {
                    R result = mapper.map(source);
                    if (result != null) {
                        return result;
                    }
                } catch (RuntimeException ignored) {
                    // try the next converter
                }
            }
            return null;
        }

        /** Tries each converter and wraps the outcome in a Result with failure details. */
        public Result<R> mapResult(T source) {
            StringBuilder errors = new StringBuilder();
            for (Mapper<T, R> mapper : mappers) {
                try {
                    R result = mapper.map(source);
                    if (result != null) {
                        return Result.ok(result);
                    }
                    errors.append("empty; ");
                } catch (RuntimeException e) {
                    errors.append(e.getMessage()).append("; ");
                }
            }
            return Result.fail(errors.length() == 0 ? "no mapper registered" : errors.toString());
        }
    }

    /** Event dispatcher that delivers one event to all listeners in order. */
    public static final class Dispatcher<E> {
        private final List<Consumer<E>> listeners = new CopyOnWriteArrayList<Consumer<E>>();

        /** Registers a listener. */
        public Dispatcher<E> register(Consumer<E> listener) {
            Objects.requireNonNull(listener, "listener must not be null");
            listeners.add(listener);
            return this;
        }

        /** Unregisters a listener. */
        public Dispatcher<E> unregister(Consumer<E> listener) {
            listeners.remove(listener);
            return this;
        }

        /** Dispatches an event; a failing listener does not block others. Returns the listener count. */
        public int dispatch(E event) {
            for (Consumer<E> listener : listeners) {
                safeRun(() -> listener.accept(event));
            }
            return listeners.size();
        }
    }
}
