package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class JLambdaKitTest {

    @Test
    void testThrowingWrap() {
        JLambdaKit.ThrowingFunction<String, Integer> throwingParse = Integer::parseInt;
        Function<String, Integer> parse = throwingParse.wrap();
        assertEquals(Integer.valueOf(42), parse.apply("42"));
        assertThrows(RuntimeException.class, () -> parse.apply("bad"));
        JLambdaKit.ThrowingConsumer<String> throwingPrint = s -> { };
        Consumer<String> print = throwingPrint.wrap();
        assertDoesNotThrow(() -> print.accept("ok"));
        JLambdaKit.ThrowingSupplier<String> throwingSup = () -> "supplied";
        Supplier<String> sup = throwingSup.wrap();
        assertEquals("supplied", sup.get());
        JLambdaKit.ThrowingPredicate<String> throwingPred = s -> s.length() > 2;
        Predicate<String> pred = throwingPred.wrap();
        assertTrue(pred.test("abcd"));
        assertFalse(pred.test("a"));
        JLambdaKit.ThrowingBiFunction<Integer, Integer, Integer> throwingBif = Integer::sum;
        BiFunction<Integer, Integer, Integer> bif = throwingBif.wrap();
        assertEquals(Integer.valueOf(3), bif.apply(1, 2));
        JLambdaKit.ThrowingBiConsumer<String, String> throwingBic = (a, b) -> { };
        BiConsumer<String, String> bic = throwingBic.wrap();
        assertDoesNotThrow(() -> bic.accept("a", "b"));
        JLambdaKit.ThrowingBiPredicate<String, String> throwingBip = Object::equals;
        BiPredicate<String, String> bip = throwingBip.wrap();
        assertTrue(bip.test("x", "x"));
        assertFalse(bip.test("x", "y"));
    }

    @Test
    void testThrowingWrapPreservesCause() {
        JLambdaKit.ThrowingSupplier<String> throwing = () -> {
            throw new java.io.IOException("io failed");
        };
        RuntimeException wrapped = assertThrows(RuntimeException.class, () -> throwing.wrap().get());
        assertNotNull(wrapped.getCause());
        assertTrue(wrapped.getCause() instanceof java.io.IOException);
    }

    @Test
    void testMemoize() {
        AtomicInteger calls = new AtomicInteger();
        JLambdaKit.MemoizedFunction<Integer, Integer> memo =
                JLambdaKit.memoize(n -> {
                    calls.incrementAndGet();
                    return n * n;
                });
        assertEquals(Integer.valueOf(36), memo.apply(6));
        assertEquals(Integer.valueOf(36), memo.apply(6));
        assertEquals(1, calls.get());
        assertEquals(1, memo.size());
        memo.clear();
        assertEquals(0, memo.size());
        memo.apply(6);
        assertEquals(2, calls.get());
    }

    @Test
    void testUsing() {
        String content = JLambdaKit.using(
                () -> new StringReader("hello"),
                reader -> {
                    char[] buf = new char[5];
                    reader.read(buf);
                    return new String(buf);
                },
                Reader::close);
        assertEquals("hello", content);
        AtomicInteger closed = new AtomicInteger();
        assertThrows(IllegalStateException.class, () ->
                JLambdaKit.using(
                        () -> new StringReader("x"),
                        (JLambdaKit.ThrowingConsumer<Reader>) reader -> {
                            throw new IllegalStateException("boom");
                        },
                        res -> closed.incrementAndGet()));
        assertEquals(1, closed.get());
    }

    @Test
    void testWhen() {
        String level = JLambdaKit.<Integer, String>when(85)
                .when(s -> s >= 90, s -> "A")
                .when(s -> s >= 60, s -> "B")
                .otherwise("C");
        assertEquals("B", level);
        String low = JLambdaKit.<Integer, String>when(30)
                .when(s -> s >= 60, s -> "pass")
                .otherwise(s -> "fail-" + s);
        assertEquals("fail-30", low);
        Optional<String> none = JLambdaKit.<Integer, String>when(1)
                .when(s -> s > 10, s -> "big").get();
        assertTrue(none.isPresent() == false);
    }

    @Test
    void testResult() {
        JLambdaKit.Result<Integer> result = JLambdaKit.Result.ok(10)
                .map(n -> n + 5)
                .flatMap(n -> JLambdaKit.Result.ok(n * 2));
        AtomicInteger successCalls = new AtomicInteger();
        result.onSuccess(v -> {
            assertEquals(Integer.valueOf(30), v);
            successCalls.incrementAndGet();
        });
        assertEquals(1, successCalls.get());
        assertTrue(result.isSuccess());
        AtomicInteger failCalls = new AtomicInteger();
        JLambdaKit.Result<Integer> failed = JLambdaKit.Result.fail("bad");
        failed.onFailure(e -> {
            assertEquals("bad", e);
            failCalls.incrementAndGet();
        });
        assertEquals(1, failCalls.get());
        assertTrue(failed.isFailure());
        assertEquals(Integer.valueOf(0), failed.orElse(0));
        assertEquals(Integer.valueOf(0), failed.map(n -> n + 1).orElse(0));
    }

    @Test
    void testForEachIndexed() {
        StringBuilder sb = new StringBuilder();
        JLambdaKit.forEachIndexed(Arrays.asList("a", "b", "c"),
                (item, idx) -> sb.append(idx).append(':').append(item).append(' '));
        assertEquals("0:a 1:b 2:c ", sb.toString());
        assertDoesNotThrow(() -> JLambdaKit.forEachIndexed(null, (item, idx) -> { }));
    }

    @Test
    void testStrategyRouter() {
        JLambdaKit.StrategyRouter<String, String> router = new JLambdaKit.StrategyRouter<String, String>();
        router.register("vip", ctx -> "VIP-" + ctx).defaultStrategy(ctx -> "NORMAL-" + ctx);
        assertEquals("VIP-u1", router.execute("vip", "u1"));
        assertEquals("NORMAL-u2", router.execute("other", "u2"));
        assertTrue(router.contains("vip"));
        assertFalse(router.contains("other"));
        assertTrue(router.<String>find("vip").isPresent());
        assertNotNull(router.get("other"));
        JLambdaKit.StrategyRouter<String, String> bare = new JLambdaKit.StrategyRouter<String, String>();
        assertThrows(IllegalStateException.class, () -> bare.execute("missing", "x"));
    }

    @Test
    void testAround() {
        long begin = System.nanoTime();
        Integer value = JLambdaKit.around("req",
                ctx -> ctx.length(),
                ctx -> { },
                (ctx, res) -> assertTrue(System.nanoTime() - begin >= 0),
                (ctx, err) -> fail("no error expected"));
        assertEquals(Integer.valueOf(3), value);
        AtomicInteger before = new AtomicInteger();
        AtomicInteger after = new AtomicInteger();
        AtomicInteger onError = new AtomicInteger();
        assertThrows(IllegalStateException.class, () ->
                JLambdaKit.around("ctx", new JLambdaKit.AroundAction<String, Integer>() {
                    @Override
                    public Integer call(String ctx) {
                        throw new IllegalStateException("boom");
                    }

                    @Override
                    public void before(String ctx) {
                        before.incrementAndGet();
                    }

                    @Override
                    public void after(String ctx, Integer result) {
                        after.incrementAndGet();
                    }

                    @Override
                    public void onError(String ctx, Throwable error) {
                        onError.incrementAndGet();
                    }
                }));
        assertEquals(1, before.get());
        assertEquals(0, after.get());
        assertEquals(1, onError.get());
    }

    @Test
    void testBatchConsume() {
        int[] page = {0};
        StringBuilder items = new StringBuilder();
        int consumed = JLambdaKit.batchConsume(() -> {
            if (page[0]++ >= 2) {
                return Collections.emptyList();
            }
            return Arrays.asList(page[0] * 10, page[0] * 10 + 1);
        }, item -> items.append(item).append(' '));
        assertEquals("10 11 20 21 ", items.toString());
        assertEquals(4, consumed);

        int[] batchPage = {0};
        AtomicInteger batches = new AtomicInteger();
        int count = JLambdaKit.batchConsumeByBatch(() -> {
            if (batchPage[0]++ >= 2) {
                return Collections.emptyList();
            }
            return Arrays.asList(batchPage[0]);
        }, batch -> batches.incrementAndGet());
        assertEquals(2, count);
        assertEquals(2, batches.get());
    }

    @Test
    void testMapperChain() {
        JLambdaKit.MapperChain<String, Integer> chain = new JLambdaKit.MapperChain<String, Integer>();
        chain.add(s -> {
            if (s.startsWith("#")) {
                throw new IllegalArgumentException("bad prefix");
            }
            return null;
        }).add(String::length);
        assertEquals(Integer.valueOf(3), chain.map("abc"));
        assertTrue(chain.mapResult("abcd").isSuccess());
        assertEquals(Integer.valueOf(4), chain.mapResult("abcd").orElse(0));
        JLambdaKit.MapperChain<String, Integer> empty = new JLambdaKit.MapperChain<String, Integer>();
        assertNull(empty.map("x"));
        assertTrue(empty.mapResult("x").isFailure());
    }

    @Test
    void testPredicateAndConsumerUtils() {
        Predicate<Integer> positiveEven = JLambdaKit.and(n -> n > 0, n -> n % 2 == 0, null);
        assertTrue(positiveEven.test(4));
        assertFalse(positiveEven.test(3));
        assertTrue(JLambdaKit.<Integer>or(n -> n < 0, n -> n > 10).test(20));
        assertTrue(JLambdaKit.negate(positiveEven).test(3));
        assertTrue(JLambdaKit.negate(null).test(3));
        assertTrue(JLambdaKit.and().test(1));
        assertFalse(JLambdaKit.or().test(1));

        StringBuilder sb = new StringBuilder();
        Consumer<String> joined = JLambdaKit.chain(
                (Consumer<String>) s -> sb.append('[').append(s),
                null,
                (Consumer<String>) s -> sb.append(']'));
        joined.accept("x");
        assertEquals("[x]", sb.toString());
    }

    @Test
    void testLazyAndRunOnce() {
        AtomicInteger lazyCalls = new AtomicInteger();
        Supplier<Long> lazy = JLambdaKit.lazy(() -> {
            lazyCalls.incrementAndGet();
            return System.currentTimeMillis();
        });
        long first = lazy.get();
        assertEquals(first, lazy.get());
        assertEquals(1, lazyCalls.get());

        AtomicInteger onceCalls = new AtomicInteger();
        Runnable once = JLambdaKit.runOnce(onceCalls::incrementAndGet);
        once.run();
        once.run();
        assertEquals(1, onceCalls.get());
    }

    @Test
    void testSafeRun() {
        AtomicInteger errors = new AtomicInteger();
        assertDoesNotThrow(() -> JLambdaKit.safeRun(() -> {
            throw new IllegalStateException("swallowed");
        }, e -> errors.incrementAndGet()));
        assertEquals(1, errors.get());
        assertDoesNotThrow(() -> JLambdaKit.safeRun(null));
    }

    @Test
    void testRetry() {
        int[] attempts = {0};
        Integer retried = JLambdaKit.retry(3, 0, e -> e instanceof IllegalStateException, () -> {
            if (++attempts[0] < 3) {
                throw new IllegalStateException("not ready");
            }
            return attempts[0];
        });
        assertEquals(Integer.valueOf(3), retried);
        assertEquals(3, attempts[0]);

        AtomicInteger runs = new AtomicInteger();
        JLambdaKit.retry(3, 0, (Runnable) runs::incrementAndGet);
        assertEquals(1, runs.get());

        assertThrows(RuntimeException.class, () ->
                JLambdaKit.retry(2, 0, (Supplier<Integer>) () -> {
                    throw new IllegalArgumentException("always");
                }));

        AtomicInteger voidAttempts = new AtomicInteger();
        assertThrows(RuntimeException.class, () ->
                JLambdaKit.retry(2, 0, e -> e instanceof IllegalStateException,
                        (Runnable) () -> {
                            voidAttempts.incrementAndGet();
                            throw new IllegalStateException("fail");
                        }));
        assertEquals(2, voidAttempts.get());
    }

    @Test
    void testCost() {
        long ms = JLambdaKit.cost(() -> {
            for (int i = 0; i < 1000; i++) {
                // busy loop
            }
        });
        assertTrue(ms >= 0);

        JLambdaKit.Pair<String, Long> timed = JLambdaKit.cost(() -> "done");
        assertEquals("done", timed.getLeft());
        assertTrue(timed.getRight() >= 0);
    }

    @Test
    void testDispatcher() {
        JLambdaKit.Dispatcher<String> dispatcher = new JLambdaKit.Dispatcher<String>();
        StringBuilder sb = new StringBuilder();
        Consumer<String> second = s -> sb.append("2:").append(s).append(' ');
        dispatcher.register(s -> sb.append("1:").append(s).append(' '))
                .register(second);
        assertEquals(2, dispatcher.dispatch("evt"));
        assertEquals("1:evt 2:evt ", sb.toString());

        dispatcher.unregister(second);
        assertEquals(1, dispatcher.dispatch("evt"));
    }

    @Test
    void testFirstNonNullAndEntities() {
        assertEquals("fallback", JLambdaKit.firstNonNull(() -> null, () -> null, () -> "fallback"));
        assertNull(JLambdaKit.firstNonNull());

        JLambdaKit.ValidationResult valid = JLambdaKit.ValidationResult.valid();
        JLambdaKit.ValidationResult invalid = JLambdaKit.ValidationResult.invalid("name required");
        assertTrue(valid.isValid());
        assertNull(valid.message());
        assertFalse(invalid.isValid());
        assertEquals("name required", invalid.getMessage());

        JLambdaKit.Pair<String, Integer> pair = JLambdaKit.Pair.of("a", 1);
        assertEquals("a", pair.getLeft());
        assertEquals(Integer.valueOf(1), pair.getRight());
    }
}
