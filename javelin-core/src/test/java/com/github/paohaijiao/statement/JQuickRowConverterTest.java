package com.github.paohaijiao.statement;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JQuickRowConverterTest {

    @Test
    void supportsGenericObjectConverter() {
        JQuickRow row = new JQuickRow();
        row.put("raw", "42");

        assertEquals(Integer.valueOf(42), row.<Integer>getObject("raw", value -> Integer.parseInt(value.toString())));
        assertEquals("42", row.<String>getObject("raw", value -> value.toString()));
        assertEquals(Integer.valueOf(-1), row.<Integer>getObject("missing", value -> Integer.parseInt(value.toString()), -1));
    }

    @Test
    void supportsTypedConverters() {
        JQuickRow row = new JQuickRow();
        row.put("text", "123");
        row.put("flag", "1");
        row.put("date", "2024-02-03");
        Date expectedDate = Date.from(LocalDate.parse("2024-02-03")
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        assertEquals("123", row.getString("text", value -> value.toString()));
        assertEquals(Integer.valueOf(123), row.getInt("text", value -> Integer.parseInt(value.toString())));
        assertEquals(Long.valueOf(123L), row.getLong("text", value -> Long.parseLong(value.toString())));
        assertEquals(Double.valueOf(123D), row.getDouble("text", value -> Double.parseDouble(value.toString())));
        assertEquals(Boolean.TRUE, row.getBoolean("flag", value -> "1".equals(value.toString())));
        assertEquals(expectedDate, row.getDate("date", value -> Date.from(LocalDate.parse(value.toString())
                .atStartOfDay(ZoneId.systemDefault()).toInstant())));
    }

    @Test
    void appliesFallbackForTypedConverters() {
        JQuickRow row = new JQuickRow();
        row.put("bad", "abc");
        Date fallback = new Date(0L);

        assertEquals("fallback", row.getString("missing", value -> value.toString(), "fallback"));
        assertEquals(Integer.valueOf(-1), row.getInt("bad", value -> Integer.parseInt(value.toString()), -1));
        assertEquals(Long.valueOf(0L), row.getLong("bad", value -> {
            throw new IllegalStateException("boom");
        }, 0L));
        assertEquals(Double.valueOf(2.5D), row.getDouble("missing", value -> Double.parseDouble(value.toString()), 2.5D));
        assertEquals(Boolean.FALSE, row.getBoolean("bad", value -> null, Boolean.FALSE));
        assertEquals(fallback, row.getDate("bad", value -> {
            throw new IllegalStateException("boom");
        }, fallback));
        assertEquals("fallback", row.<String>getObject("bad", value -> {
            throw new IllegalStateException("boom");
        }, "fallback"));
    }

    @Test
    void returnsNullWhenConverterCannotConvertAndNoDefault() {
        JQuickRow row = new JQuickRow();
        row.put("bad", "abc");

        assertNull(row.getString("bad", value -> null));
        assertNull(row.getInt("bad", value -> Integer.parseInt(value.toString())));
        assertNull(row.getLong("missing", value -> Long.parseLong(value.toString())));
        assertNull(row.getDouble("bad", value -> {
            throw new IllegalStateException("boom");
        }));
        assertNull(row.getBoolean("bad", value -> null));
        assertNull(row.getDate("bad", value -> null));
        assertNull(row.<Object>getObject("bad", value -> {
            throw new IllegalStateException("boom");
        }));
    }
}
