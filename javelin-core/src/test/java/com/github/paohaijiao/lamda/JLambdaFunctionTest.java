package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class JLambdaFunctionTest {

    @Test
    void testSafeAndOptional() {
        Function<String, Integer> safe = JLambdaFunction.safe(Integer::parseInt, 0);
        assertEquals(12, safe.apply("12"));
        assertEquals(0, safe.apply(null));
        assertEquals(0, safe.apply("abc"));

        Function<String, Optional<Integer>> optional = JLambdaFunction.optional(Integer::parseInt);
        assertEquals(Optional.of(12), optional.apply("12"));
        assertEquals(Optional.empty(), optional.apply(null));
    }

    @Test
    void testIfElseAndNot() {
        Function<Integer, String> sign = JLambdaFunction.ifElse(
                i -> i > 0, i -> "positive", i -> "non-positive");
        assertEquals("positive", sign.apply(1));
        assertEquals("non-positive", sign.apply(-1));

        Predicate<String> notEmpty = JLambdaFunction.not(String::isEmpty);
        assertTrue(notEmpty.test("a"));
        assertFalse(notEmpty.test(""));
    }

    @Test
    void testComposeFunctions() {
        List<Function<?, ?>> functions = new ArrayList<Function<?, ?>>();
        functions.add((Function<Integer, Integer>) i -> i + 1);
        functions.add((Function<Integer, Integer>) i -> i * 2);

        assertEquals(8, JLambdaFunction.<Integer, Integer>andThen(functions).apply(3));
        assertEquals(7, JLambdaFunction.<Integer, Integer>compose(functions).apply(3));
        assertEquals(3, JLambdaFunction.<Integer, Integer>andThen(null).apply(3));
    }

    @Test
    void testConstantAndFirstNonNull() {
        assertEquals(5, JLambdaFunction.constant(5).apply("anything"));
        assertNull(JLambdaFunction.constant(null).apply("anything"));
        assertEquals("a", JLambdaFunction.firstNonNull(() -> null, () -> "a", () -> "b"));
        assertNull(JLambdaFunction.firstNonNull(() -> null, null));
        assertNull(JLambdaFunction.firstNonNull((java.util.function.Supplier<String>[]) null));
    }

    @Test
    void testMemoize() {
        AtomicInteger calls = new AtomicInteger();
        Function<Integer, Integer> doubled = JLambdaFunction.memoize(i -> {
            calls.incrementAndGet();
            return i * 2;
        });
        assertEquals(6, doubled.apply(3));
        assertEquals(6, doubled.apply(3));
        assertEquals(1, calls.get());
        assertThrows(NullPointerException.class, () -> doubled.apply(null));
    }
}
