package com.github.paohaijiao.function;

import org.junit.jupiter.api.Test;

import java.lang.FunctionalInterface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JValueConvertFunctionTest {

    @Test
    void isFunctionalInterface() {
        assertTrue(JValueConvertFunction.class.isAnnotationPresent(FunctionalInterface.class));
    }

    @Test
    void convertUsesLambda() {
        JValueConvertFunction<Integer> length = value -> value.toString().length();
        assertEquals(3, length.convert("abc"));
    }

    @Test
    void convertOrDefaultHandlesNullValue() {
        JValueConvertFunction<Integer> length = value -> value.toString().length();
        assertEquals(-1, length.convertOrDefault(null, -1));
    }

    @Test
    void convertOrDefaultHandlesNullResult() {
        JValueConvertFunction<Integer> alwaysNull = value -> null;
        assertEquals(7, alwaysNull.convertOrDefault("abc", 7));
    }

    @Test
    void convertOrDefaultHandlesException() {
        JValueConvertFunction<Integer> broken = value -> {
            throw new IllegalStateException("boom");
        };
        assertEquals(9, broken.convertOrDefault("abc", 9));
        assertNull(broken.convertOrDefault("abc", null));
    }
}
