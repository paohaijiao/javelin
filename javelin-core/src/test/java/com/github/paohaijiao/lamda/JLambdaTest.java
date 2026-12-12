package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class JLambdaTest {

    @Test
    void testSafeBiFunction() {
        BiFunction<Integer, Integer, Integer> div = JLambda.safeBiFunction((a, b) -> a / b, -1);
        assertEquals(2, div.apply(6, 3).intValue());
        assertEquals(-1, div.apply(1, 0).intValue());
    }

    @Test
    void testSafeFunction() {
        Function<String, Integer> parse = JLambda.safeFunction(Integer::parseInt, -1);
        assertEquals(42, parse.apply("42").intValue());
        assertEquals(-1, parse.apply("abc").intValue());
        assertEquals(-1, parse.apply(null).intValue());
    }

    @Test
    void testSafeListFunctionWithMultipleArgs() {
        Function<List<?>, Integer> sum3 = args -> {
            int total = 0;
            for (Object arg : args) {
                total += (Integer) arg;
            }
            return total;
        };

        Function<List<?>, Integer> safe = JLambda.safeListFunction(sum3, -1);
        assertEquals(6, safe.apply(Arrays.asList(1, 2, 3)).intValue());
        assertEquals(10, safe.apply(Arrays.asList(1, 2, 3, 4)).intValue());
        assertEquals(-1, safe.apply(null).intValue());

        // 立即执行版本，无需先拿到 Function
        assertEquals(6, JLambda.safeApplyList(Arrays.asList(1, 2, 3), sum3, -1).intValue());
        assertEquals(-1, JLambda.safeApplyList(Arrays.asList(1, "bad", 3), sum3, -1).intValue());
    }

    @Test
    void testSafeApply() {
        assertEquals(42, JLambda.safeApply("42", Integer::parseInt, -1).intValue());
        assertEquals(-1, JLambda.safeApply("x", Integer::parseInt, -1).intValue());
    }
}
