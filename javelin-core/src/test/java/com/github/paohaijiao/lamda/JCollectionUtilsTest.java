package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JCollectionUtilsTest {

    @Test
    void testChunk() {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
        List<List<Integer>> chunks = JCollectionUtils.chunk(numbers, 2);
        assertEquals(3, chunks.size());
        assertEquals(Arrays.asList(1, 2), chunks.get(0));
        assertEquals(Arrays.asList(3, 4), chunks.get(1));
        assertEquals(Arrays.asList(5), chunks.get(2));

        assertEquals(Collections.emptyList(), JCollectionUtils.chunk(numbers, 0));
        assertEquals(Collections.emptyList(), JCollectionUtils.chunk(Collections.<Integer>emptyList(), 2));
    }

    @Test
    void testPage() {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals(Arrays.asList(1, 2), JCollectionUtils.page(numbers, 1, 2));
        assertEquals(Arrays.asList(3, 4), JCollectionUtils.page(numbers, 2, 2));
        assertEquals(Arrays.asList(5), JCollectionUtils.page(numbers, 3, 2));
        assertEquals(Collections.emptyList(), JCollectionUtils.page(numbers, 4, 2));
        assertEquals(Collections.emptyList(), JCollectionUtils.page(numbers, 0, 2));
        assertEquals(Collections.emptyList(), JCollectionUtils.page(numbers, 1, 0));
        assertEquals(Collections.emptyList(), JCollectionUtils.page(Collections.<Integer>emptyList(), 1, 2));
    }

    @Test
    void testZipWithIndex() {
        List<Map.Entry<Integer, String>> zipped = JCollectionUtils.zipWithIndex(Arrays.asList("a", "b"));
        assertEquals(2, zipped.size());
        assertEquals(Integer.valueOf(0), zipped.get(0).getKey());
        assertEquals("a", zipped.get(0).getValue());
        assertEquals(Integer.valueOf(1), zipped.get(1).getKey());
        assertEquals("b", zipped.get(1).getValue());
        assertEquals(Collections.emptyList(), JCollectionUtils.zipWithIndex(new ArrayList<String>()));
    }

    @Test
    void testSetOperations() {
        List<String> left = Arrays.asList("a", "b", "c", "c");
        List<String> right = Arrays.asList("c", "d", "a");

        assertEquals(Arrays.asList("a", "b", "c", "d"), JCollectionUtils.union(left, right));
        assertEquals(Arrays.asList("a", "c"), JCollectionUtils.intersection(left, right));
        assertEquals(Arrays.asList("a", "c"), JCollectionUtils.intersection(left, new HashSet<String>(right)));
        assertEquals(Arrays.asList("b"), JCollectionUtils.difference(left, right));

        assertEquals(Arrays.asList("a", "b", "c"), JCollectionUtils.union(left, null));
        assertEquals(Collections.emptyList(), JCollectionUtils.intersection(left, Collections.<String>emptyList()));
        assertEquals(left, JCollectionUtils.difference(left, null));
    }

    @Test
    void testFrequency() {
        Map<String, Long> freq = JCollectionUtils.frequency(Arrays.asList("a", "b", "a", "c", "a"));
        assertEquals(Long.valueOf(3), freq.get("a"));
        assertEquals(Long.valueOf(1), freq.get("b"));
        assertEquals(Long.valueOf(1), freq.get("c"));
        assertEquals(new ArrayList<String>(freq.keySet()), Arrays.asList("a", "b", "c"));

        assertEquals(Collections.emptyMap(), JCollectionUtils.frequency(Collections.<String>emptyList()));
    }
}
