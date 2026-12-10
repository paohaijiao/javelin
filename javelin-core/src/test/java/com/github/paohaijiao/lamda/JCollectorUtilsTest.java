package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class JCollectorUtilsTest {

    static class Sale {
        final String region;
        final String product;
        final int amount;

        Sale(String region, String product, int amount) {
            this.region = region;
            this.product = product;
            this.amount = amount;
        }
    }

    private static final List<Sale> SALES = Arrays.asList(
            new Sale("east", "A", 10),
            new Sale("east", "B", 20),
            new Sale("east", "A", 5),
            new Sale("west", "A", 7),
            new Sale("west", "B", 3));

    @Test
    void testCountingAndSumming() {
        Map<String, Long> counts = JCollectorUtils.countBy(SALES, s -> s.region);
        assertEquals(Long.valueOf(3), counts.get("east"));
        assertEquals(Long.valueOf(2), counts.get("west"));

        Map<String, Integer> sums = JCollectorUtils.sumIntBy(SALES, s -> s.region, s -> s.amount);
        assertEquals(Integer.valueOf(35), sums.get("east"));
        assertEquals(Integer.valueOf(10), sums.get("west"));

        Map<String, Double> avgs = JCollectorUtils.avgBy(SALES, s -> s.region, s -> s.amount);
        assertEquals(35.0 / 3, avgs.get("east"), 0.0001);
        assertEquals(5.0, avgs.get("west"), 0.0001);

        Map<String, Long> longSums = JCollectorUtils.sumLongBy(SALES, s -> s.product, s -> (long) s.amount);
        assertEquals(Long.valueOf(22), longSums.get("A"));

        Map<String, Double> doubleSums = JCollectorUtils.sumDoubleBy(SALES, s -> s.product, s -> (double) s.amount);
        assertEquals(22.0, doubleSums.get("A"), 0.0001);
    }

    @Test
    void testCollectorsUsableWithStream() {
        Map<String, Integer> sums = SALES.stream().collect(JCollectorUtils.summingIntBy(s -> s.region, s -> s.amount));
        assertEquals(Integer.valueOf(35), sums.get("east"));

        List<Sale> distinct = SALES.stream().collect(JCollectorUtils.distinctBy(s -> s.product));
        assertEquals(2, distinct.size());
        assertEquals("A", distinct.get(0).product);
        assertEquals("B", distinct.get(1).product);
    }

    @Test
    void testSummaryStatistics() {
        Map<String, java.util.IntSummaryStatistics> stats =
                SALES.stream().collect(JCollectorUtils.summarizingIntBy(s -> s.region, s -> s.amount));
        assertEquals(3, stats.get("east").getCount());
        assertEquals(20, stats.get("east").getMax());
        assertEquals(5, stats.get("east").getMin());

        Map<String, java.util.LongSummaryStatistics> longStats =
                SALES.stream().collect(JCollectorUtils.summarizingLongBy(s -> s.region, s -> (long) s.amount));
        assertEquals(35L, longStats.get("east").getSum());

        Map<String, java.util.DoubleSummaryStatistics> doubleStats =
                SALES.stream().collect(JCollectorUtils.summarizingDoubleBy(s -> s.region, s -> (double) s.amount));
        assertEquals(35.0, doubleStats.get("east").getSum(), 0.0001);
    }

    @Test
    void testMaxMinAndGroupingByTwo() {
        Comparator<Sale> byAmount = Comparator.comparingInt(s -> s.amount);
        Map<String, Sale> max = JCollectorUtils.maxValueBy(SALES, s -> s.region, byAmount);
        assertEquals(20, max.get("east").amount);
        assertEquals(7, max.get("west").amount);

        Map<String, Sale> min = JCollectorUtils.minValueBy(SALES, s -> s.region, byAmount);
        assertEquals(5, min.get("east").amount);
        assertEquals(3, min.get("west").amount);

        Map<String, Map<String, Integer>> nested = SALES.stream().collect(
                JCollectorUtils.groupingByTwo(s -> s.region, s -> s.product, Collectors.summingInt(s -> s.amount)));
        assertEquals(Integer.valueOf(15), nested.get("east").get("A"));
        assertEquals(Integer.valueOf(20), nested.get("east").get("B"));
        assertEquals(Integer.valueOf(7), nested.get("west").get("A"));
    }

    @Test
    void testJoinAndEmptyInputs() {
        assertEquals("10,20,5,7,3", JCollectorUtils.join(SALES, s -> String.valueOf(s.amount), ","));

        assertEquals(Collections.emptyMap(), JCollectorUtils.countBy(Collections.<Sale>emptyList(), s -> s.region));
        assertEquals(Collections.emptyMap(), JCollectorUtils.sumIntBy(new ArrayList<Sale>(), s -> s.region, s -> s.amount));
        assertEquals(Collections.emptyMap(), JCollectorUtils.avgBy(Collections.<Sale>emptyList(), s -> s.region, s -> s.amount));
        assertEquals(Collections.emptyMap(), JCollectorUtils.maxValueBy(Collections.<Sale>emptyList(), s -> s.region, Comparator.comparingInt(s -> s.amount)));
        assertEquals(Collections.emptyList(), JCollectorUtils.distinct(Collections.<Sale>emptyList(), s -> s.product));
        assertEquals("", JCollectorUtils.join(Collections.<Sale>emptyList(), s -> s.product, ","));

        assertEquals(Optional.of(20), SALES.stream()
                .collect(JCollectorUtils.maxBy(s -> s.region, Comparator.comparingInt(s -> s.amount)))
                .get("east").map(s -> s.amount));
    }
}
