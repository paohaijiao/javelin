package com.github.paohaijiao.statement;

import com.github.paohaijiao.function.JValueConvertFunction;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JQuickRowTemporalTest {

    @Test
    void readsDirectTemporalValues() {
        LocalDate date = LocalDate.of(2024, 2, 3);
        LocalTime time = LocalTime.of(11, 22, 33);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        ZonedDateTime zoned = dateTime.atZone(ZoneId.of("Asia/Shanghai"));
        Instant instant = zoned.toInstant();

        JQuickRow row = new JQuickRow();
        row.put("date", date);
        row.put("time", time);
        row.put("dateTime", dateTime);
        row.put("zoned", zoned);
        row.put("instant", instant);

        assertEquals(date, row.getLocalDate("date"));
        assertEquals(time, row.getLocalTime("time"));
        assertEquals(dateTime, row.getLocalDateTime("dateTime"));
        assertEquals(zoned, row.getZonedDateTime("zoned"));
        assertEquals(instant, row.getInstant("instant"));

        assertEquals(date, row.getAsConverted("date", LocalDate.class));
        assertEquals(time, row.getAsConverted("time", LocalTime.class));
        assertEquals(dateTime, row.getAsConverted("dateTime", LocalDateTime.class));
        assertEquals(zoned, row.getAsConverted("zoned", ZonedDateTime.class));
        assertEquals(instant, row.getAsConverted("instant", Instant.class));
    }

    @Test
    void convertsInstantAndDateSources() {
        Instant instant = Instant.parse("2024-02-03T03:22:33Z");
        ZoneId zone = ZoneId.systemDefault();
        JQuickRow row = new JQuickRow();
        row.put("instant", instant);
        row.put("date", Date.from(instant));
        row.put("sqlDate", java.sql.Date.valueOf(LocalDate.of(2024, 2, 3)));

        assertEquals(instant.atZone(zone).toLocalDate(), row.getLocalDate("instant"));
        assertEquals(instant.atZone(zone).toLocalTime(), row.getLocalTime("instant"));
        assertEquals(instant.atZone(zone).toLocalDateTime(), row.getLocalDateTime("instant"));
        assertEquals(instant.atZone(zone), row.getZonedDateTime("instant"));
        assertEquals(instant, row.getInstant("instant"));

        assertEquals(instant.atZone(zone).toLocalDate(), row.getLocalDate("date"));
        assertEquals(instant, row.getInstant("date"));
        assertEquals(LocalDate.of(2024, 2, 3), row.getLocalDate("sqlDate"));
    }

    @Test
    void parsesIsoStrings() {
        String zonedText = "2024-02-03T11:22:33+08:00[Asia/Shanghai]";
        String instantText = "2024-02-03T03:22:33Z";
        JQuickRow row = new JQuickRow();
        row.put("date", "2024-02-03");
        row.put("time", "11:22:33");
        row.put("dateTime", "2024-02-03T11:22:33");
        row.put("zoned", zonedText);
        row.put("instant", instantText);

        assertEquals(LocalDate.of(2024, 2, 3), row.getLocalDate("date"));
        assertEquals(LocalTime.of(11, 22, 33), row.getLocalTime("time"));
        assertEquals(LocalDateTime.of(2024, 2, 3, 11, 22, 33), row.getLocalDateTime("dateTime"));
        assertEquals(ZonedDateTime.parse(zonedText), row.getZonedDateTime("zoned"));
        assertEquals(Instant.parse(instantText), row.getInstant("instant"));
    }

    @Test
    void parsesCustomPatterns() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 2, 3, 11, 22, 33);
        ZoneId zone = ZoneId.systemDefault();
        JQuickRow row = new JQuickRow();
        row.put("date", "2024/02/03");
        row.put("time", "11-22-33");
        row.put("dateTime", "2024-02-03 11:22:33");
        row.put("zoned", "2024-02-03 11:22:33");
        row.put("instant", "2024-02-03 11:22:33");

        assertEquals(LocalDate.of(2024, 2, 3), row.getLocalDate("date", "yyyy/MM/dd"));
        assertEquals(LocalTime.of(11, 22, 33), row.getLocalTime("time", "HH-mm-ss"));
        assertEquals(dateTime, row.getLocalDateTime("dateTime", "yyyy-MM-dd HH:mm:ss"));
        assertEquals(dateTime.atZone(zone), row.getZonedDateTime("zoned", "yyyy-MM-dd HH:mm:ss"));
        assertEquals(dateTime.atZone(zone).toInstant(), row.getInstant("instant", "yyyy-MM-dd HH:mm:ss"));
    }

    @Test
    void usesDefaultValuesForMissingOrNullColumns() {
        LocalDate date = LocalDate.of(2020, 1, 1);
        LocalTime time = LocalTime.of(1, 2, 3);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        ZonedDateTime zoned = dateTime.atZone(ZoneId.systemDefault());
        Instant instant = zoned.toInstant();

        JQuickRow row = new JQuickRow();
        row.put("nullValue", null);

        assertEquals(date, row.getLocalDate("missing", date));
        assertEquals(date, row.getLocalDate("nullValue", date));
        assertEquals(time, row.getLocalTime("missing", time));
        assertEquals(time, row.getLocalTime("nullValue", time));
        assertEquals(dateTime, row.getLocalDateTime("missing", dateTime));
        assertEquals(dateTime, row.getLocalDateTime("nullValue", dateTime));
        assertEquals(zoned, row.getZonedDateTime("missing", zoned));
        assertEquals(zoned, row.getZonedDateTime("nullValue", zoned));
        assertEquals(instant, row.getInstant("missing", instant));
        assertEquals(instant, row.getInstant("nullValue", instant));

        assertNull(row.getLocalDate("missing"));
        assertNull(row.getLocalTime("missing"));
        assertNull(row.getLocalDateTime("missing"));
        assertNull(row.getZonedDateTime("missing"));
        assertNull(row.getInstant("missing"));
    }

    @Test
    void supportsFunctionalConverters() {
        JQuickRow row = new JQuickRow();
        row.put("custom", "2024-02-03|11:22:33");
        JValueConvertFunction<LocalDateTime> converter = value -> {
            String[] parts = value.toString().split("\\|");
            return LocalDateTime.of(LocalDate.parse(parts[0]), LocalTime.parse(parts[1]));
        };

        assertEquals(LocalDateTime.of(2024, 2, 3, 11, 22, 33), row.getLocalDateTime("custom", converter));
        assertEquals("converted", row.getAs("custom", value -> "converted", "fallback"));
        assertEquals("fallback", row.getAs("missing", value -> "converted", "fallback"));
        assertEquals("fallback", row.getAs("custom", value -> {
            throw new IllegalStateException("boom");
        }, "fallback"));
        assertNull(row.getAs("missing", value -> "converted"));
    }

    @Test
    void returnsNullForInvalidValues() {
        JQuickRow row = new JQuickRow();
        row.put("bad", "not-a-date");

        assertNull(row.getLocalDate("bad"));
        assertNull(row.getLocalTime("bad"));
        assertNull(row.getLocalDateTime("bad"));
        assertNull(row.getZonedDateTime("bad"));
        assertNull(row.getInstant("bad"));
        assertNull(row.getAsConverted("bad", Instant.class));
    }
}
