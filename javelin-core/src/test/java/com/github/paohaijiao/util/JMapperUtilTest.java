package com.github.paohaijiao.util;

import com.github.paohaijiao.lamda.JMapperUtil;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class JMapperUtilTest {

    @Test
    void testMap() {
        List<String> words = Arrays.asList("a", "bb", "ccc");
        assertEquals(Arrays.asList(1, 2, 3), JMapperUtil.map(words, String::length));
        assertEquals(Arrays.asList(1, 2, 3), JMapperUtil.mapList(words, String::length));
        assertEquals(Arrays.asList(2, 3), JMapperUtil.map(words, s -> s.length() > 1, String::length));
        assertEquals(Arrays.asList(1, null, 3), JMapperUtil.map(Arrays.asList("a", null, "ccc"), s -> s == null ? null : s.length()));
    }

    @Test
    void testMapNotNullAndSet() {
        assertEquals(Arrays.asList(1, 3), JMapperUtil.mapNotNull(Arrays.asList("a", null, "ccc"), s -> s == null ? null : s.length()));
        Set<Integer> lengths = JMapperUtil.mapToSet(Arrays.asList("a", "bb", "a"), String::length);
        assertEquals(2, lengths.size());
        assertTrue(lengths.contains(1));
        assertTrue(lengths.contains(2));
    }

    @Test
    void testMapToMap() {
        List<String> words = Arrays.asList("a", "bb", "ccc");
        Map<Integer, String> byLength = JMapperUtil.mapToMap(words, String::length, Function.identity());
        assertEquals("a", byLength.get(1));
        assertEquals("bb", byLength.get(2));
        Map<Integer, String> joined = JMapperUtil.mapToMap(Arrays.asList("a", "bb", "cc"), String::length, Function.identity(), (first, second) -> first + second);
        assertEquals("bbcc", joined.get(2));
    }

    @Test
    void testGroupBy() {
        List<String> words = Arrays.asList("a", "bb", "cc", "ddd");
        Map<Integer, List<String>> grouped = JMapperUtil.groupBy(words, String::length);
        assertEquals(Arrays.asList("a"), grouped.get(1));
        assertEquals(Arrays.asList("bb", "cc"), grouped.get(2));
        Map<Integer, List<Integer>> mapped = JMapperUtil.groupBy(words, String::length, String::length);
        assertEquals(Arrays.asList(2, 2), mapped.get(2));
    }

    @Test
    void testFlatMapAndJoin() {
        List<List<String>> nested = Arrays.asList(Arrays.asList("a", "b"), Collections.<String>emptyList(), Arrays.asList("c"));
        assertEquals(Arrays.asList("a", "b", "c"), JMapperUtil.flatMap(nested, Function.identity()));
        assertEquals(Arrays.asList("a", "b", "c"), JMapperUtil.flatMap(Arrays.asList("a", null, "b,c"), s -> s == null ? null : Arrays.asList(s.split(","))));
        assertEquals("a,b,c", JMapperUtil.join(Arrays.asList("a", "b", "c"), Function.identity(), ","));
    }

    @Test
    void testOptional() {
        assertEquals(Optional.of(3), JMapperUtil.mapIfPresent(Optional.of("abc"), String::length));
        assertEquals(Optional.empty(), JMapperUtil.mapIfPresent(Optional.<String>empty(), String::length));
        assertEquals(Optional.empty(), JMapperUtil.mapIfPresent(null, String::length));
        assertEquals(3, JMapperUtil.mapOrElse(Optional.of("abc"), String::length, 0));
        assertEquals(0, JMapperUtil.mapOrElse(Optional.<String>empty(), String::length, 0));
    }

    @Test
    void testEmptyInputs() {
        assertTrue(JMapperUtil.map(null, String::length).isEmpty());
        assertTrue(JMapperUtil.map(Collections.<String>emptyList(), String::length).isEmpty());
        assertTrue(JMapperUtil.mapToSet(null, String::length).isEmpty());
        assertTrue(JMapperUtil.mapToMap(null, String::length, Function.identity()).isEmpty());
        assertTrue(JMapperUtil.groupBy(null, String::length).isEmpty());
        assertTrue(JMapperUtil.flatMap(null, Function.identity()).isEmpty());
        assertEquals("", JMapperUtil.join(null, Function.identity(), ","));
        assertThrows(NullPointerException.class, () -> JMapperUtil.map(null, (Function<String, Integer>) null));
    }
}
