package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JNumberUtilsTest {

    private static final java.util.List<Item> ITEMS = Arrays.asList(
            new Item(10, 100L, 1.5, "a", 2),
            new Item(2, 20L, 2.0, "a", null),
            new Item(3, 3L, 4.0, "b", 3)
    );

    @Test
    void testScalarArithmetic() {
        assertEquals(6, JNumberUtils.sum(1, 2, 3));
        assertEquals(0, JNumberUtils.sum());
        assertEquals(6L, JNumberUtils.sum(1L, 2L, 3L));
        assertEquals(6.0, JNumberUtils.sum(1.0, 2.0, 3.0), 0.0001);

        assertEquals(5, JNumberUtils.subtract(10, 2, 3));
        assertEquals(5L, JNumberUtils.subtract(10L, 2L, 3L));
        assertEquals(5.0, JNumberUtils.subtract(10.0, 2.0, 3.0), 0.0001);

        assertEquals(6, JNumberUtils.product(1, 2, 3));
        assertEquals(1, JNumberUtils.product());
        assertEquals(6000L, JNumberUtils.product(100L, 20L, 3L));
        assertEquals(6.0, JNumberUtils.product(1.0, 2.0, 3.0), 0.0001);

        assertEquals(4.0, JNumberUtils.divide(24, 2, 3), 0.0001);
        assertEquals(1, JNumberUtils.mod(7, 3));
        assertEquals(1L, JNumberUtils.mod(7L, 3L));
        assertThrows(ArithmeticException.class, () -> JNumberUtils.divide(1, 0));
        assertThrows(ArithmeticException.class, () -> JNumberUtils.mod(1, 0));
    }

    @Test
    void testScalarHelpers() {
        assertEquals(9, JNumberUtils.max(3, 9, 5));
        assertEquals(3, JNumberUtils.min(3, 9, 5));
        assertEquals(9L, JNumberUtils.max(3L, 9L));
        assertEquals(3L, JNumberUtils.min(3L, 9L));
        assertEquals(9.0, JNumberUtils.max(3.0, 9.0), 0.0001);
        assertEquals(3.0, JNumberUtils.min(3.0, 9.0), 0.0001);
        assertEquals(5, JNumberUtils.abs(-5));
        assertEquals(5L, JNumberUtils.abs(-5L));
        assertEquals(5.0, JNumberUtils.abs(-5.0), 0.0001);
        assertEquals(1024L, JNumberUtils.pow(2L, 10));
        assertEquals(0L, JNumberUtils.pow(2L, -1));
        assertEquals(0.25, JNumberUtils.pow(2.0, -2), 0.0001);
        assertEquals(2.35, JNumberUtils.round(2.345, 2), 0.0001);
        assertEquals(5, JNumberUtils.clamp(9, 0, 5));
        assertEquals(0, JNumberUtils.clamp(-1, 0, 5));
        assertEquals(5.0, JNumberUtils.clamp(9.0, 0.0, 5.0), 0.0001);
        assertEquals(0.0, JNumberUtils.clamp(-1.0, 0.0, 5.0), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> JNumberUtils.clamp(1, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> JNumberUtils.clamp(1.0, 5.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> JNumberUtils.round(1.0, -1));
    }

    @Test
    void testLegacyAggregations() {
        assertEquals(15, JNumberUtils.sum(ITEMS, Item::intVal));
        assertEquals(5, JNumberUtils.sumNullable(ITEMS, item -> item.nullableVal));
        assertEquals(13, JNumberUtils.sumIf(ITEMS, item -> item.intVal > 2, Item::intVal));
        assertEquals(2L, JNumberUtils.countIf(ITEMS, item -> "a".equals(item.group)));
        assertEquals(5, JNumberUtils.avgIf(ITEMS, item -> true, Item::intVal));
        assertEquals(5, JNumberUtils.avg(ITEMS, Item::intVal));
        assertEquals(5.0, JNumberUtils.avgAsDouble(ITEMS, Item::intVal), 0.0001);
        assertEquals(10, JNumberUtils.max(ITEMS, Item::intVal));
        assertEquals(2, JNumberUtils.min(ITEMS, Item::intVal));
        assertEquals(3L, JNumberUtils.count(ITEMS));
        assertEquals(10, JNumberUtils.maxOptional(ITEMS, Item::intVal).orElse(0));
        assertEquals(2, JNumberUtils.minOptional(ITEMS, Item::intVal).orElse(0));
        java.util.IntSummaryStatistics stats = JNumberUtils.summary(ITEMS, Item::intVal);
        assertEquals(3, stats.getCount());
        assertEquals(15, stats.getSum());
        assertEquals(2, stats.getMin());
        assertEquals(10, stats.getMax());
        assertEquals(5.0, stats.getAverage(), 0.0001);
        Map<String, Integer> sums = JNumberUtils.groupSum(ITEMS, item -> item.group, Item::intVal);
        assertEquals(12, sums.get("a"));
        assertEquals(3, sums.get("b"));
        Map<String, Integer> avgs = JNumberUtils.groupAvg(ITEMS, item -> item.group, Item::intVal);
        assertEquals(6, avgs.get("a"));
        assertEquals(3, avgs.get("b"));
        Map<String, Long> counts = JNumberUtils.groupCount(ITEMS, item -> item.group);
        assertEquals(2L, counts.get("a"));
        assertEquals(1L, counts.get("b"));

        assertEquals(Arrays.asList(10, 3), JNumberUtils.topN(ITEMS, Item::intVal, 2));
        assertEquals(Arrays.asList(2, 3), JNumberUtils.bottomN(ITEMS, Item::intVal, 2));
    }

    @Test
    void testListAggregation() {
        assertEquals(15, JNumberUtils.sum(ITEMS, Item::intVal));
        assertEquals(123L, JNumberUtils.sumAsLong(ITEMS, Item::longVal));
        assertEquals(7.5, JNumberUtils.sumAsDouble(ITEMS, Item::doubleVal), 0.0001);

        assertEquals(5, JNumberUtils.subtract(ITEMS, Item::intVal));
        assertEquals(77L, JNumberUtils.subtractAsLong(ITEMS, Item::longVal));
        assertEquals(1.5 - 2.0 - 4.0, JNumberUtils.subtractAsDouble(ITEMS, Item::doubleVal), 0.0001);

        assertEquals(60, JNumberUtils.product(ITEMS, Item::intVal));
        assertEquals(6000L, JNumberUtils.productAsLong(ITEMS, Item::longVal));
        assertEquals(12.0, JNumberUtils.productAsDouble(ITEMS, Item::doubleVal), 0.0001);
        assertEquals(1.5 / 2.0 / 4.0, JNumberUtils.divide(ITEMS, Item::doubleVal), 0.0001);
    }

    @Test
    void testNullableAndConditional() {
        List<Item> withNulls = Arrays.asList(ITEMS.get(0), null, ITEMS.get(1));
        assertEquals(8, JNumberUtils.subtract(withNulls, Item::intVal));
        assertEquals(20, JNumberUtils.product(withNulls, Item::intVal));
        assertEquals(6, JNumberUtils.productNullable(ITEMS, item -> item.nullableVal));
        assertEquals(-1, JNumberUtils.subtractNullable(ITEMS, item -> item.nullableVal));
        assertEquals(20, JNumberUtils.productIf(ITEMS, item -> "a".equals(item.group), Item::intVal));
        assertEquals(7, JNumberUtils.subtractIf(ITEMS, item -> item.intVal > 2, Item::intVal));
    }

    @Test
    void testStatistics() {
        assertEquals(8, JNumberUtils.range(ITEMS, Item::intVal));
        assertEquals(97L, JNumberUtils.rangeAsLong(ITEMS, Item::longVal));
        assertEquals(2.5, JNumberUtils.rangeAsDouble(ITEMS, Item::doubleVal), 0.0001);
        assertEquals(2.0, JNumberUtils.median(ITEMS, Item::doubleVal), 0.0001);
        assertEquals(3.5 / 3, JNumberUtils.variance(ITEMS, Item::doubleVal), 0.0001);
        assertEquals(Math.sqrt(3.5 / 3), JNumberUtils.stdDev(ITEMS, Item::doubleVal), 0.0001);

        Map<String, Integer> grouped = JNumberUtils.groupProduct(ITEMS, item -> item.group, Item::intVal);
        assertEquals(20, grouped.get("a"));
        assertEquals(3, grouped.get("b"));
    }

    @Test
    void testEmptyInputs() {
        List<Item> empty = Collections.emptyList();

        assertEquals(0, JNumberUtils.sum(empty, Item::intVal));
        assertEquals(0, JNumberUtils.sumNullable(empty, item -> item.nullableVal));
        assertEquals(0, JNumberUtils.sumIf(empty, item -> true, Item::intVal));
        assertEquals(0L, JNumberUtils.countIf(empty, item -> true));
        assertEquals(0, JNumberUtils.avgIf(empty, item -> true, Item::intVal));
        assertEquals(0, JNumberUtils.avg(empty, Item::intVal));
        assertEquals(0.0, JNumberUtils.avgAsDouble(empty, Item::intVal), 0.0001);
        assertEquals(0, JNumberUtils.max(empty, Item::intVal));
        assertEquals(0, JNumberUtils.min(empty, Item::intVal));
        assertEquals(0L, JNumberUtils.count(empty));
        assertFalse(JNumberUtils.maxOptional(empty, Item::intVal).isPresent());
        assertFalse(JNumberUtils.minOptional(empty, Item::intVal).isPresent());
        assertEquals(0, JNumberUtils.summary(empty, Item::intVal).getCount());
        assertTrue(JNumberUtils.groupSum(empty, item -> item.group, Item::intVal).isEmpty());
        assertTrue(JNumberUtils.groupAvg(empty, item -> item.group, Item::intVal).isEmpty());
        assertTrue(JNumberUtils.groupCount(empty, item -> item.group).isEmpty());
        assertTrue(JNumberUtils.topN(empty, Item::intVal, 2).isEmpty());
        assertTrue(JNumberUtils.bottomN(empty, Item::intVal, 2).isEmpty());

        assertEquals(0L, JNumberUtils.sumAsLong(empty, Item::longVal));
        assertEquals(0.0, JNumberUtils.sumAsDouble(empty, Item::doubleVal), 0.0001);
        assertEquals(0, JNumberUtils.subtract(empty, Item::intVal));
        assertEquals(0L, JNumberUtils.subtractAsLong(empty, Item::longVal));
        assertEquals(0.0, JNumberUtils.subtractAsDouble(empty, Item::doubleVal), 0.0001);
        assertEquals(1, JNumberUtils.product(empty, Item::intVal));
        assertEquals(1L, JNumberUtils.productAsLong(empty, Item::longVal));
        assertEquals(1.0, JNumberUtils.productAsDouble(empty, Item::doubleVal), 0.0001);
        assertEquals(1.0, JNumberUtils.divide(empty, Item::doubleVal), 0.0001);
        assertEquals(1, JNumberUtils.productNullable(empty, item -> item.nullableVal));
        assertEquals(0, JNumberUtils.subtractNullable(empty, item -> item.nullableVal));
        assertEquals(1, JNumberUtils.productIf(empty, item -> true, Item::intVal));
        assertEquals(0, JNumberUtils.subtractIf(empty, item -> true, Item::intVal));
        assertEquals(0, JNumberUtils.range(empty, Item::intVal));
        assertEquals(0L, JNumberUtils.rangeAsLong(empty, Item::longVal));
        assertEquals(0.0, JNumberUtils.rangeAsDouble(empty, Item::doubleVal), 0.0001);
        assertEquals(0.0, JNumberUtils.median(empty, Item::doubleVal), 0.0001);
        assertEquals(0.0, JNumberUtils.variance(empty, Item::doubleVal), 0.0001);
        assertEquals(0.0, JNumberUtils.stdDev(empty, Item::doubleVal), 0.0001);
        assertTrue(JNumberUtils.groupProduct(empty, item -> item.group, Item::intVal).isEmpty());

        assertThrows(ArithmeticException.class,
                () -> JNumberUtils.divide(Arrays.asList(ITEMS.get(0), new Item(1, 1L, 0.0, "c", 1)), Item::doubleVal));
    }

    @Test
    void testFieldMethodReferences() {
        // Function<T, ? extends Number> 形式的方法引用，getter 返回包装类型
        assertEquals(5D, JNumberUtils.sumField(ITEMS, item -> item.nullableVal), 0.0001);
        assertEquals(5D / 3, JNumberUtils.avgField(ITEMS, item -> item.nullableVal), 0.0001);
        assertEquals(7.5D, JNumberUtils.sumField(ITEMS, Item::doubleVal), 0.0001);

        Item richest = JNumberUtils.maxField(ITEMS, Item::doubleVal);
        assertEquals(4.0, richest.doubleVal, 0.0001);
        Item poorest = JNumberUtils.minField(ITEMS, Item::doubleVal);
        assertEquals(1.5, poorest.doubleVal, 0.0001);

        assertEquals(15, JNumberUtils.computeField(ITEMS, Item::intVal, 0, Integer::sum).intValue());
        assertEquals(java.math.BigDecimal.valueOf(7.5),
                JNumberUtils.computeField(ITEMS, item -> java.math.BigDecimal.valueOf(item.doubleVal),
                        java.math.BigDecimal.ZERO, java.math.BigDecimal::add));

        assertEquals(0D, JNumberUtils.sumField(Collections.<Item>emptyList(), Item::doubleVal), 0.0001);
        assertNull(JNumberUtils.maxField(Collections.<Item>emptyList(), Item::doubleVal));
    }

    static class Item {
        final int intVal;

        final long longVal;

        final double doubleVal;

        final String group;

        final Integer nullableVal;

        Item(int intVal, long longVal, double doubleVal, String group, Integer nullableVal) {
            this.intVal = intVal;
            this.longVal = longVal;
            this.doubleVal = doubleVal;
            this.group = group;
            this.nullableVal = nullableVal;
        }

        int intVal() {
            return intVal;
        }

        long longVal() {
            return longVal;
        }

        double doubleVal() {
            return doubleVal;
        }

        String group() {
            return group;
        }
    }
}
