package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class JStreamUtilsTest {

    private static final List<Integer> NUMBERS = Arrays.asList(5, 3, 9, 1, 3, 7);

    @Test
    void testStreamFactories() {
        assertEquals(6, JStreamUtils.stream(NUMBERS).count());
        assertEquals(0, JStreamUtils.stream(null).count());
        assertEquals(0, JStreamUtils.parallelStream(null).count());
        assertEquals(Arrays.asList(3, 2, 1), JStreamUtils.of(3, 2, 1).collect(Collectors.toList()));
        assertEquals(Collections.emptyList(), JStreamUtils.of().collect(Collectors.toList()));
        assertEquals(Arrays.asList(1, 2, 3), JStreamUtils.iterate(1, n -> n + 1, 3).collect(Collectors.toList()));
        assertEquals(Arrays.asList(7, 7), JStreamUtils.generate(() -> 7, 2).collect(Collectors.toList()));
        assertEquals(0, JStreamUtils.iterate(1, n -> n + 1, -1).count());
        assertEquals(Arrays.asList(1, 2, 3, 4), JStreamUtils.concat(Stream.of(1, 2), Stream.of(3), Stream.of(4)).collect(Collectors.toList()));
        assertEquals(Arrays.asList(1, 2), JStreamUtils.concat(Stream.of(1, 2), null).collect(Collectors.toList()));
    }

    @Test
    void testIntermediateOperations() {
        List<Integer> result = JStreamUtils
                .filter(NUMBERS.stream(), n -> n > 3)
                .map(n -> n * 2)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        assertEquals(Arrays.asList(18, 14, 10), result);
        List<Integer> sorted = JStreamUtils.sorted(NUMBERS.stream()).collect(Collectors.toList());
        assertEquals(Arrays.asList(1, 3, 3, 5, 7, 9), sorted);
        List<Integer> distinct = JStreamUtils.distinctBy(NUMBERS.stream(), n -> n % 4).collect(Collectors.toList());
        assertEquals(Arrays.asList(5, 3), distinct);
        assertEquals(Arrays.asList(3, 9), JStreamUtils.limit(JStreamUtils.skip(NUMBERS.stream(), 1), 2).collect(Collectors.toList()));
        List<String> flat = JStreamUtils.flatMap(Stream.of("ab", "cd"), s -> Stream.of(s.split(""))).collect(Collectors.toList());
        assertEquals(Arrays.asList("a", "b", "c", "d"), flat);
        assertEquals(0, JStreamUtils.filter(null, n -> true).count());
    }

    @Test
    void testReduceAndCollect() {
        Optional<Integer> max = JStreamUtils.reduce(NUMBERS.stream(), (a, b) -> a > b ? a : b);
        assertEquals(Integer.valueOf(9), max.orElse(null));
        int sum = JStreamUtils.reduce(NUMBERS.stream(), 0, Integer::sum);
        assertEquals(28, sum);
        int lengthSum = JStreamUtils.mapReduce(Stream.of("a", "bb", "ccc"), String::length, 0, Integer::sum);
        assertEquals(6, lengthSum);
        List<Integer> list = JStreamUtils.toList(NUMBERS.stream());
        assertEquals(NUMBERS, list);
        Set<Integer> set = JStreamUtils.toSet(NUMBERS.stream());
        assertEquals(5, set.size());
        Map<Integer, Integer> map = JStreamUtils.toMap(Stream.of("a", "bb", "ccc"), String::length, String::length);
        assertEquals(Integer.valueOf(1), map.get(1));
        assertEquals(Integer.valueOf(3), map.get(3));
        Map<Integer, Long> grouped = JStreamUtils.collect(Stream.of(1, 2, 3), Collectors.groupingBy(n -> n % 2, Collectors.counting()));
        assertEquals(Long.valueOf(2), grouped.get(1));
    }

    @Test
    void testTerminalOperations() {
        assertEquals(28, JStreamUtils.sumInt(NUMBERS.stream(), n -> n));
        assertEquals(28L, JStreamUtils.sumLong(NUMBERS.stream(), n -> (long) n));
        assertEquals(28.0, JStreamUtils.sumDouble(NUMBERS.stream(), n -> (double) n), 0.0001);
        assertEquals("5,3,9,1,3,7", JStreamUtils.join(NUMBERS.stream(), String::valueOf, ","));
        assertEquals(2, JStreamUtils.count(NUMBERS.stream(), n -> n == 3));
        assertTrue(JStreamUtils.anyMatch(NUMBERS.stream(), n -> n == 9));
        assertFalse(JStreamUtils.allMatch(NUMBERS.stream(), n -> n > 1));
        assertTrue(JStreamUtils.noneMatch(NUMBERS.stream(), n -> n < 0));
        assertEquals(Integer.valueOf(5), JStreamUtils.findFirst(NUMBERS.stream()).orElse(null));
        assertTrue(JStreamUtils.findFirst(Stream.<Integer>empty()).isPresent() == false);
        assertTrue(NUMBERS.contains(JStreamUtils.findAny(NUMBERS.stream()).orElse(null)));
        AtomicInteger count = new AtomicInteger();
        JStreamUtils.forEach(NUMBERS.stream(), n -> count.incrementAndGet());
        assertEquals(6, count.get());
        assertEquals(0, JStreamUtils.sumInt(Stream.<Integer>empty(), n -> n));
        assertEquals("", JStreamUtils.join(null, String::valueOf, ","));
        assertEquals(0, JStreamUtils.count(null, n -> true));
    }

    @Test
    void testReduceAndParallel() {
        assertEquals(Optional.of(28), JStreamUtils.reduce(NUMBERS.stream(), Integer::sum));
        assertEquals(Optional.empty(), JStreamUtils.reduce(Stream.<Integer>empty(), Integer::sum));
        assertEquals(28, JStreamUtils.reduce(NUMBERS.stream(), 0, Integer::sum));
        assertEquals(6, JStreamUtils.mapReduce(NUMBERS.stream(), n -> 1, 0, Integer::sum));
        assertEquals(5, JStreamUtils.<Integer, Integer>mapReduce(null, n -> n, 5, Integer::sum));
        assertTrue(JStreamUtils.parallel(Stream.of(1, 2)).isParallel());
        assertFalse(JStreamUtils.sequential(JStreamUtils.parallel(Stream.of(1, 2))).isParallel());
        assertTrue(JStreamUtils.parallelStream(NUMBERS).isParallel());
        Map<Integer, Integer> map = JStreamUtils.toMap(NUMBERS.stream(), n -> n, n -> n * 10);
        assertEquals(90, map.get(9));
        assertEquals(30, map.get(3));
        Set<Integer> set = JStreamUtils.toSet(NUMBERS.stream());
        assertEquals(5, set.size());
        AtomicInteger sum = new AtomicInteger();
        JStreamUtils.parallelForEach(NUMBERS.stream(), sum::addAndGet);
        assertEquals(28, sum.get());
    }

    @Test
    void testPipeAndPeek() {
        List<Function<?, ?>> functions = new ArrayList<Function<?, ?>>();
        functions.add((Function<String, Integer>) Integer::parseInt);
        functions.add((Function<Integer, Integer>) n -> n * 2);
        Integer piped = JStreamUtils.pipe("21", functions);
        assertEquals(Integer.valueOf(42), piped);
        assertEquals("value", JStreamUtils.pipe("value", null));
        List<Function<?, ?>> withNull = Arrays.asList(null, (Function<String, String>) s -> s + "!");
        assertEquals("a!", JStreamUtils.<String, String>pipe("a", withNull));
        AtomicInteger seen = new AtomicInteger();
        List<Integer> peeked = JStreamUtils.peek(NUMBERS.stream(), n -> seen.incrementAndGet()).collect(Collectors.toList());
        assertEquals(6, seen.get());
        assertEquals(6, peeked.size());
    }

    @Test
    void testMethodReferenceFieldCalculation() {
        List<Item> items = Arrays.asList(new Item("a", 10, 1.5), new Item("b", 20, 2.5), new Item("c", 30, 3.0));
        assertEquals(60D, JStreamUtils.sum(items, Item::getAmount), 0.0001);
        assertEquals(60D, JStreamUtils.sum(items.stream(), Item::getAmount), 0.0001);
        assertEquals(7.0D, JStreamUtils.sum(items, Item::getScore), 0.0001);
        assertEquals(20D, JStreamUtils.avg(items, Item::getAmount), 0.0001);
        assertEquals(20D, JStreamUtils.avg(items.stream(), Item::getAmount), 0.0001);

        assertEquals("c", JStreamUtils.maxBy(items, Item::getAmount).get().name);
        assertEquals("a", JStreamUtils.minBy(items.stream(), Item::getAmount).get().name);
        assertEquals("c", JStreamUtils.maxBy(items, Item::getScore).get().name);

        // compute：apply 提取 + BinaryOperator 计算，支持 BigDecimal 等任意类型
        assertEquals(60, JStreamUtils.compute(items, Item::getAmount, 0, Integer::sum).intValue());
        assertEquals(60, JStreamUtils.compute(items.stream(), Item::getAmount, 0, Integer::sum).intValue());
        assertEquals("abc", JStreamUtils.compute(items, Item::getName, "", String::concat));

        // 空集合 / null 字段
        assertEquals(0D, JStreamUtils.sum(Collections.<Item>emptyList(), Item::getAmount), 0.0001);
        assertEquals(0D, JStreamUtils.avg((Collection<Item>) null, Item::getAmount), 0.0001);
        assertFalse(JStreamUtils.maxBy(Collections.<Item>emptyList(), Item::getAmount).isPresent());
        assertEquals(0D, JStreamUtils.sum(Arrays.asList(new Item("n", null, null)), Item::getAmount), 0.0001);
    }

    private static final class Item {
        private final String name;

        private final Integer amount;

        private final Double score;

        private Item(String name, Integer amount, Double score) {
            this.name = name;
            this.amount = amount;
            this.score = score;
        }

        private String getName() {
            return name;
        }

        private Integer getAmount() {
            return amount;
        }

        private Double getScore() {
            return score;
        }
    }
}
