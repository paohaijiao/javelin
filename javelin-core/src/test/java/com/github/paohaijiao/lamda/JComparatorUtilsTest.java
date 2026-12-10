package com.github.paohaijiao.lamda;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JComparatorUtilsTest {

    static class User {
        final String name;
        final int age;
        final long score;

        User(String name, int age, long score) {
            this.name = name;
            this.age = age;
            this.score = score;
        }
    }

    private static final List<User> USERS = Arrays.asList(
            new User("Bob", 30, 100L),
            new User("Alice", 25, 200L),
            new User("Alice", 20, 150L));

    @Test
    void testByAndByDesc() {
        Comparator<User> byName = JComparatorUtils.by(u -> u.name);
        List<User> sorted = JComparatorUtils.sort(USERS, byName);
        assertEquals("Alice", sorted.get(0).name);
        assertEquals("Alice", sorted.get(1).name);
        assertEquals("Bob", sorted.get(2).name);

        List<User> desc = JComparatorUtils.sort(USERS, JComparatorUtils.byDesc(u -> u.name));
        assertEquals("Bob", desc.get(0).name);

        List<User> byAgeDesc = JComparatorUtils.sort(USERS, JComparatorUtils.byDesc(u -> u.age));
        assertEquals(30, byAgeDesc.get(0).age);
    }

    @Test
    void testPrimitiveExtractors() {
        List<User> byAge = JComparatorUtils.sort(USERS, JComparatorUtils.byInt(u -> u.age));
        assertEquals(20, byAge.get(0).age);
        assertEquals(30, byAge.get(2).age);

        List<User> byScore = JComparatorUtils.sort(USERS, JComparatorUtils.byLong(u -> u.score));
        assertEquals(100L, byScore.get(0).score);

        List<User> byDouble = JComparatorUtils.sort(USERS, JComparatorUtils.byDouble(u -> (double) u.score));
        assertEquals(100L, byDouble.get(0).score);
    }

    @Test
    void testChain() {
        Comparator<User> cmp = JComparatorUtils.chain(
                JComparatorUtils.by(u -> u.name),
                JComparatorUtils.byInt(u -> u.age));
        List<User> sorted = JComparatorUtils.sort(USERS, cmp);
        assertEquals("Alice", sorted.get(0).name);
        assertEquals(20, sorted.get(0).age);
        assertEquals("Alice", sorted.get(1).name);
        assertEquals(25, sorted.get(1).age);

        Comparator<User> withNull = JComparatorUtils.chain(
                JComparatorUtils.by(u -> u.name), null,
                JComparatorUtils.byInt(u -> u.age));
        assertEquals(sorted, JComparatorUtils.sort(USERS, withNull));
    }

    @Test
    void testNullsFirstLastAndReversed() {
        List<String> values = Arrays.asList("b", null, "a");
        Comparator<String> natural = JComparatorUtils.naturalOrder();
        assertEquals(Arrays.asList(null, "a", "b"),
                JComparatorUtils.sort(values, JComparatorUtils.nullsFirst(natural)));
        assertEquals(Arrays.asList("a", "b", null),
                JComparatorUtils.sort(values, JComparatorUtils.nullsLast(natural)));
        assertEquals(Arrays.asList("b", "a"),
                JComparatorUtils.sort(Arrays.asList("a", "b"), JComparatorUtils.reverseOrder()));

        Comparator<String> reversed = JComparatorUtils.reversed(natural);
        assertEquals(Arrays.asList("b", "a"), JComparatorUtils.sort(Arrays.asList("a", "b"), reversed));
    }

    @Test
    void testMaxMinAndEmptyInputs() {
        Comparator<User> byAge = JComparatorUtils.byInt(u -> u.age);
        assertEquals(30, JComparatorUtils.max(USERS, byAge).age);
        assertEquals(20, JComparatorUtils.min(USERS, byAge).age);

        assertEquals(Collections.emptyList(), JComparatorUtils.sort(Collections.<User>emptyList(), byAge));
        assertNull(JComparatorUtils.max(Collections.<User>emptyList(), byAge));
        assertNull(JComparatorUtils.min(Collections.<User>emptyList(), byAge));

        List<Integer> natural = Arrays.asList(3, 1, 2);
        assertEquals(Arrays.asList(1, 2, 3), JComparatorUtils.sort(natural, null));
    }
}
