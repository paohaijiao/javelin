/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Copyright (c) [2025-2099] Martin (goudingcheng@gmail.com)
 */
package com.github.paohaijiao.statement;


import com.github.paohaijiao.console.JConsole;
import com.github.paohaijiao.function.JValueConvertFunction;
import com.github.paohaijiao.statement.asm.JQuickRowOptimizer;
import com.github.paohaijiao.statement.asm.JQuickRowToBeanConverter;


import java.io.Serializable;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class JQuickRow implements Map<String, Object> , Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<String, Object> data;

    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new ConcurrentHashMap<>();

    private static final JConsole console = JConsole.initConsoleEnvironment();

    private static final JValueConvertFunction<LocalDate> LOCAL_DATE_CONVERTER = JQuickRow::toLocalDate;

    private static final JValueConvertFunction<LocalTime> LOCAL_TIME_CONVERTER = JQuickRow::toLocalTime;

    private static final JValueConvertFunction<LocalDateTime> LOCAL_DATE_TIME_CONVERTER = JQuickRow::toLocalDateTime;

    private static final JValueConvertFunction<ZonedDateTime> ZONED_DATE_TIME_CONVERTER = JQuickRow::toZonedDateTime;

    private static final JValueConvertFunction<Instant> INSTANT_CONVERTER = JQuickRow::toInstant;


    /**
     * Creates an empty JRow with no associated table name.
     */
    public JQuickRow() {
        this.data = new HashMap<>();
    }

    /**
     * Creates a JRow with the specified initial capacity for the underlying HashMap.
     * 用于已知字段数量的场景，避免 HashMap 扩容开销（ASM 转换、批量转换等）
     *
     * @param initialCapacity HashMap 初始容量
     */
    public JQuickRow(int initialCapacity) {
        this.data = new HashMap<>(initialCapacity);
    }

    /**
     * Creates a JRow initialized with the given map data.
     *
     * @param data the initial data for this row
     */
    public JQuickRow(Map<String, Object> data) {
        this.data = new HashMap<>(data);
    }

    /**
     * 【高性能内部 API，请勿业务使用】返回内部 HashMap 直接引用。
     * 供 ASM 动态生成的转换器、BeanIntrospector 等批量转换场景使用，
     * 用于跳过 JQuickRow.put 接口方法的虚分派开销，以及避免中间 HashMap 对象。
     * <p>
     * <b>注意：业务代码请勿调用，直接修改返回的 Map 会绕过 JQuickRow 封装逻辑！</b>
     *
     * @return 内部持有的 HashMap 引用
     */
    @Deprecated
    public Map<String, Object> internalMap() {
        return this.data;
    }




    @Override
    public int size() {
        return data.size();
    }

    @Override
    public boolean isEmpty() {
        return data.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return data.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return data.containsValue(value);
    }

    @Override
    public Object get(Object key) {
        return data.get(key);
    }

    @Override
    public Object put(String key, Object value) {
        return data.put(key, value);
    }

    @Override
    public Object remove(Object key) {
        return data.remove(key);
    }

    @Override
    public void putAll(Map<? extends String, ?> m) {
        data.putAll(m);
    }

    @Override
    public void clear() {
        data.clear();
    }

    @Override
    public Set<String> keySet() {
        return data.keySet();
    }

    @Override
    public Collection<Object> values() {
        return data.values();
    }

    @Override
    public Set<Entry<String, Object>> entrySet() {
        return data.entrySet();
    }

    /**
     * Gets the value for the specified column as a String.
     *
     * @param columnName the column name
     * @return the String value, or null if the value is null
     * @throws ClassCastException if the value is not a String
     */
    public String getString(String columnName) {
        return (String) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as an Integer.
     *
     * @param columnName the column name
     * @return the Integer value, or null if the value is null
     * @throws ClassCastException if the value is not an Integer
     */
    public Integer getInt(String columnName) {
        return (Integer) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as a Long.
     *
     * @param columnName the column name
     * @return the Long value, or null if the value is null
     * @throws ClassCastException if the value is not a Long
     */
    public Long getLong(String columnName) {
        return (Long) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as a Double.
     *
     * @param columnName the column name
     * @return the Double value, or null if the value is null
     * @throws ClassCastException if the value is not a Double
     */
    public Double getDouble(String columnName) {
        return (Double) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as a Boolean.
     *
     * @param columnName the column name
     * @return the Boolean value, or null if the value is null
     * @throws ClassCastException if the value is not a Boolean
     */
    public Boolean getBoolean(String columnName) {
        return (Boolean) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as a Date.
     *
     * @param columnName the column name
     * @return the Date value, or null if the value is null
     * @throws ClassCastException if the value is not a Date
     */
    public Date getDate(String columnName) {
        return (Date) data.get(columnName);
    }

    /**
     * Gets the value for the specified column as a Date.
     *
     * @param columnName the column name
     * @return the Date value, or null if the value is null
     * @throws ClassCastException if the value is not a Date
     */
    public Date getDate(String columnName, String format) {
        String value = (String) data.get(columnName);
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        try {
            Date date = sdf.parse(value);
            return date;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Gets the value for the specified column as a Object.
     *
     * @param columnName the column name
     * @return the Object value, or null if the value is null
     * @throws ClassCastException
     */
    public Object getObject(String columnName) {
        return data.get(columnName);
    }
    /**
     * Gets the value for the specified column with default value if null.
     *
     * @param columnName the column name
     * @param defaultValue the default value to return if the value is null
     * @return the value, or defaultValue if the value is null
     */
    public Object getObject(String columnName, Object defaultValue) {
        Object value = data.get(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as String with default value.
     *
     * @param columnName the column name
     * @param defaultValue the default value
     * @return the String value, or defaultValue if null
     */
    public String getString(String columnName, String defaultValue) {
        String value = getString(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Integer with default value.
     *
     * @param columnName the column name
     * @param defaultValue the default value
     * @return the Integer value, or defaultValue if null
     */
    public Integer getInt(String columnName, Integer defaultValue) {
        Integer value = getInt(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Long with default value.
     *
     * @param columnName the column name
     * @param defaultValue the default value
     * @return the Long value, or defaultValue if null
     */
    public Long getLong(String columnName, Long defaultValue) {
        Long value = getLong(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Double with default value.
     *
     * @param columnName the column name
     * @param defaultValue the default value
     * @return the Double value, or defaultValue if null
     */
    public Double getDouble(String columnName, Double defaultValue) {
        Double value = getDouble(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Boolean with default value.
     *
     * @param columnName the column name
     * @param defaultValue the default value
     * @return the Boolean value, or defaultValue if null
     */
    public Boolean getBoolean(String columnName, Boolean defaultValue) {
        Boolean value = getBoolean(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value with a generic converter.
     */
    public <T> T getObject(String columnName, JValueConvertFunction<T> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value with a generic converter and fallback.
     */
    public <T> T getObject(String columnName, JValueConvertFunction<T> converter, T defaultValue) {
        T value = getObject(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as String with a converter.
     */
    public String getString(String columnName, JValueConvertFunction<String> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as String with a converter and fallback.
     */
    public String getString(String columnName, JValueConvertFunction<String> converter, String defaultValue) {
        String value = getString(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Integer with a converter.
     */
    public Integer getInt(String columnName, JValueConvertFunction<Integer> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Integer with a converter and fallback.
     */
    public Integer getInt(String columnName, JValueConvertFunction<Integer> converter, Integer defaultValue) {
        Integer value = getInt(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Long with a converter.
     */
    public Long getLong(String columnName, JValueConvertFunction<Long> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Long with a converter and fallback.
     */
    public Long getLong(String columnName, JValueConvertFunction<Long> converter, Long defaultValue) {
        Long value = getLong(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Double with a converter.
     */
    public Double getDouble(String columnName, JValueConvertFunction<Double> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Double with a converter and fallback.
     */
    public Double getDouble(String columnName, JValueConvertFunction<Double> converter, Double defaultValue) {
        Double value = getDouble(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Boolean with a converter.
     */
    public Boolean getBoolean(String columnName, JValueConvertFunction<Boolean> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Boolean with a converter and fallback.
     */
    public Boolean getBoolean(String columnName, JValueConvertFunction<Boolean> converter, Boolean defaultValue) {
        Boolean value = getBoolean(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Date with a converter.
     */
    public Date getDate(String columnName, JValueConvertFunction<Date> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Date with a converter and fallback.
     */
    public Date getDate(String columnName, JValueConvertFunction<Date> converter, Date defaultValue) {
        Date value = getDate(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as String, converting if necessary.
     *
     * @param columnName the column name
     * @return the String representation of the value, or null if the value is null
     */
    public String getStringConverted(String columnName) {
        Object value = data.get(columnName);
        return value != null ? value.toString() : null;
    }

    /**
     * Gets the value as Integer, converting if possible.
     *
     * @param columnName the column name
     * @return the Integer value, or null if conversion fails or value is null
     */
    public Integer getIntConverted(String columnName) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Gets the value as Long, converting if possible.
     *
     * @param columnName the column name
     * @return the Long value, or null if conversion fails or value is null
     */
    public Long getLongConverted(String columnName) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Gets the value as Double, converting if possible.
     *
     * @param columnName the column name
     * @return the Double value, or null if conversion fails or value is null
     */
    public Double getDoubleConverted(String columnName) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Gets the value as Boolean, converting if possible.
     *
     * @param columnName the column name
     * @return the Boolean value, or null if conversion fails or value is null
     */
    public Boolean getBooleanConverted(String columnName) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof String) {
            String str = (String) value;
            if ("true".equalsIgnoreCase(str) || "1".equals(str)) return true;
            if ("false".equalsIgnoreCase(str) || "0".equals(str)) return false;
        }
        if (value instanceof Number) return ((Number) value).intValue() != 0;
        return null;
    }
    /**
     * Checks if the row contains the specified column.
     *
     * @param columnName the column name
     * @return true if the column exists
     */
    public boolean hasColumn(String columnName) {
        return data.containsKey(columnName);
    }

    /**
     * Checks if the specified column's value is null.
     *
     * @param columnName the column name
     * @return true if the column exists and its value is null
     */
    public boolean isNull(String columnName) {
        return data.containsKey(columnName) && data.get(columnName) == null;
    }
    /**
     * Gets multiple column values as a new map.
     *
     * @param columnNames the column names to retrieve
     * @return a map containing only the specified columns
     */
    public JQuickRow getColumns(String... columnNames) {
        JQuickRow result = new JQuickRow();
        for (String columnName : columnNames) {
            if (data.containsKey(columnName)) {
                result.put(columnName, data.get(columnName));
            }
        }
        return result;
    }
    /**
     * Removes multiple columns from this row.
     *
     * @param columnNames the column names to remove
     */
    public void removeColumns(String... columnNames) {
        for (String columnName : columnNames) {
            data.remove(columnName);
        }
    }

    /**
     * Gets the value for the specified column with type conversion.
     *
     * @param columnName the column name
     * @param type the target type class
     * @param <T> the type parameter
     * @return the converted value, or null if conversion fails
     */
    @SuppressWarnings("unchecked")
    public <T> T getAsConverted(String columnName, Class<T> type) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (type.isInstance(value)) return (T) value;
        if (type == String.class) return (T) value.toString();
        if (type == Integer.class) return (T) toInteger(value);
        if (type == Long.class) return (T) toLong(value);
        if (type == Double.class) return (T) toDouble(value);
        if (type == Float.class) return (T) toFloat(value);
        if (type == Boolean.class) return (T) toBoolean(value);
        if (type == Short.class) return (T) toShort(value);
        if (type == Byte.class) return (T) toByte(value);
        if (type == LocalDate.class) return (T) toLocalDate(value);
        if (type == LocalTime.class) return (T) toLocalTime(value);
        if (type == LocalDateTime.class) return (T) toLocalDateTime(value);
        if (type == ZonedDateTime.class) return (T) toZonedDateTime(value);
        if (type == Instant.class) return (T) toInstant(value);
        if (type == Date.class && value instanceof String) return (T) toDate((String) value);
        return null;
    }
    /**
     * Gets the value or throws an exception if the column does not exist.
     *
     * @param columnName the column name
     * @return the value
     * @throws IllegalArgumentException if the column does not exist
     */
    public Object require(String columnName) {
        if (!data.containsKey(columnName)) {
            throw new IllegalArgumentException("Required column '" + columnName + "' does not exist");
        }
        return data.get(columnName);
    }
    /**
     * Gets the value or throws an exception if the column does not exist or value is null.
     *
     * @param columnName the column name
     * @return the non-null value
     * @throws IllegalArgumentException if the column does not exist or value is null
     */
    public Object requireNonNull(String columnName) {
        Object value = require(columnName);
        if (value == null) {
            throw new IllegalArgumentException("Required column '" + columnName + "' has null value");
        }
        return value;
    }
    /**
     * Returns a builder for getting values with fallback options.
     *
     * @param columnName the column name
     * @return a ValueGetter builder
     */
    public ValueGetter getOr(String columnName) {
        return new ValueGetter(columnName);
    }
    /**
     * Merges another row into this row (overwrites existing keys).
     *
     * @param other the other row to merge from
     * @return this row for chaining
     */
    public JQuickRow merge(JQuickRow other) {
        if (other != null) {
            this.data.putAll(other.data);
        }
        return this;
    }
    public class ValueGetter {

        private final String columnName;

        private Object value;

        private ValueGetter(String columnName) {
            this.columnName = columnName;
            this.value = data.get(columnName);
        }

        /**
         * Provides a default value if the column value is null.
         */
        public Object orDefault(Object defaultValue) {
            return value != null ? value : defaultValue;
        }

        /**
         * Provides a value from another column if this column's value is null.
         */
        public Object orColumn(String otherColumnName) {
            if (value != null) return value;
            return data.get(otherColumnName);
        }

        /**
         * Provides a value from a supplier if this column's value is null.
         */
        public Object orSupply(java.util.function.Supplier<?> supplier) {
            return value != null ? value : supplier.get();
        }

        /**
         * Throws an exception if the value is null.
         */
        public Object orThrow() {
            if (value == null) {
                throw new IllegalStateException("Column '" + columnName + "' is null");
            }
            return value;
        }

        /**
         * Throws a custom exception if the value is null.
         */
        public Object orThrow(java.util.function.Supplier<? extends RuntimeException> exceptionSupplier) {
            if (value == null) {
                throw exceptionSupplier.get();
            }
            return value;
        }
    }
    /**
     * Merges another row into this row with a merge strategy for duplicate keys.
     *
     * @param other the other row to merge from
     * @param mergeFunction function to resolve conflicts (oldValue, newValue) -> mergedValue
     * @return this row for chaining
     */
    public JQuickRow merge(JQuickRow other, java.util.function.BinaryOperator<Object> mergeFunction) {
        if (other == null) return this;
        for (Map.Entry<String, Object> entry : other.data.entrySet()) {
            String key = entry.getKey();
            Object newValue = entry.getValue();
            if (this.data.containsKey(key)) {
                Object oldValue = this.data.get(key);
                this.data.put(key, mergeFunction.apply(oldValue, newValue));
            } else {
                this.data.put(key, newValue);
            }
        }
        return this;
    }
    /**
     * Creates a new row with only the specified columns.
     *
     * @param columnNames columns to keep
     * @return a new JQuickRow with only the specified columns
     */
    public JQuickRow select(String... columnNames) {
        Map<String, Object> selected = new HashMap<>();
        for (String columnName : columnNames) {
            if (data.containsKey(columnName)) {
                selected.put(columnName, data.get(columnName));
            }
        }
        return new JQuickRow(selected);
    }
    /**
     * Creates a new row without the specified columns.
     *
     * @param columnNames columns to exclude
     * @return a new JQuickRow without the specified columns
     */
    public JQuickRow except(String... columnNames) {
        Map<String, Object> filtered = new HashMap<>(data);
        for (String columnName : columnNames) {
            filtered.remove(columnName);
        }
        return new JQuickRow(filtered);
    }
    /**
     * Gets the type of the value for the specified column.
     *
     * @param columnName the column name
     * @return the Class of the value, or null if column doesn't exist or value is null
     */
    public Class<?> getColumnType(String columnName) {
        Object value = data.get(columnName);
        return value != null ? value.getClass() : null;
    }
    /**
     * Checks if the column value is a number.
     *
     * @param columnName the column name
     * @return true if the value is a Number
     */
    public boolean isNumber(String columnName) {
        Object value = data.get(columnName);
        return value instanceof Number;
    }
    /**
     * Checks if the column value is a string.
     *
     * @param columnName the column name
     * @return true if the value is a String
     */
    public boolean isString(String columnName) {
        Object value = data.get(columnName);
        return value instanceof String;
    }

    /**
     * Checks if the column value is a date.
     *
     * @param columnName the column name
     * @return true if the value is a Date
     */
    public boolean isDate(String columnName) {
        Object value = data.get(columnName);
        return value instanceof Date;
    }

    /**
     * Checks if the column value is a boolean.
     *
     * @param columnName the column name
     * @return true if the value is a Boolean
     */
    public boolean isBoolean(String columnName) {
        Object value = data.get(columnName);
        return value instanceof Boolean;
    }
    /**
     * Gets the value as Date with multiple format attempts.
     *
     * @param columnName the column name
     * @param formats the possible date formats
     * @return the Date value, or null if none of the formats work
     */
    public Date getDate(String columnName, String... formats) {
        String value = (String) data.get(columnName);
        if (value == null) return null;

        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                return sdf.parse(value);
            } catch (Exception e) {
                // continue to next format
            }
        }
        return null;
    }

    /**
     * Gets the value as LocalDate.
     */
    public LocalDate getLocalDate(String columnName) {
        return convertColumn(columnName, LOCAL_DATE_CONVERTER);
    }

    /**
     * Gets the value as LocalDate with a fallback.
     */
    public LocalDate getLocalDate(String columnName, LocalDate defaultValue) {
        LocalDate value = getLocalDate(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as LocalDate using the given date pattern.
     */
    public LocalDate getLocalDate(String columnName, String pattern) {
        return toLocalDate(data.get(columnName), pattern);
    }

    /**
     * Gets the value as LocalDate using a custom converter.
     */
    public LocalDate getLocalDate(String columnName, JValueConvertFunction<LocalDate> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as LocalTime.
     */
    public LocalTime getLocalTime(String columnName) {
        return convertColumn(columnName, LOCAL_TIME_CONVERTER);
    }

    /**
     * Gets the value as LocalTime with a fallback.
     */
    public LocalTime getLocalTime(String columnName, LocalTime defaultValue) {
        LocalTime value = getLocalTime(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as LocalTime using the given time pattern.
     */
    public LocalTime getLocalTime(String columnName, String pattern) {
        return toLocalTime(data.get(columnName), pattern);
    }

    /**
     * Gets the value as LocalTime using a custom converter.
     */
    public LocalTime getLocalTime(String columnName, JValueConvertFunction<LocalTime> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as LocalDateTime.
     */
    public LocalDateTime getLocalDateTime(String columnName) {
        return convertColumn(columnName, LOCAL_DATE_TIME_CONVERTER);
    }

    /**
     * Gets the value as LocalDateTime with a fallback.
     */
    public LocalDateTime getLocalDateTime(String columnName, LocalDateTime defaultValue) {
        LocalDateTime value = getLocalDateTime(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as LocalDateTime using the given date-time pattern.
     */
    public LocalDateTime getLocalDateTime(String columnName, String pattern) {
        return toLocalDateTime(data.get(columnName), pattern);
    }

    /**
     * Gets the value as LocalDateTime using a custom converter.
     */
    public LocalDateTime getLocalDateTime(String columnName, JValueConvertFunction<LocalDateTime> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as ZonedDateTime.
     */
    public ZonedDateTime getZonedDateTime(String columnName) {
        return convertColumn(columnName, ZONED_DATE_TIME_CONVERTER);
    }

    /**
     * Gets the value as ZonedDateTime with a fallback.
     */
    public ZonedDateTime getZonedDateTime(String columnName, ZonedDateTime defaultValue) {
        ZonedDateTime value = getZonedDateTime(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as ZonedDateTime using the given pattern.
     */
    public ZonedDateTime getZonedDateTime(String columnName, String pattern) {
        return toZonedDateTime(data.get(columnName), pattern);
    }

    /**
     * Gets the value as ZonedDateTime using a custom converter.
     */
    public ZonedDateTime getZonedDateTime(String columnName, JValueConvertFunction<ZonedDateTime> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value as Instant.
     */
    public Instant getInstant(String columnName) {
        return convertColumn(columnName, INSTANT_CONVERTER);
    }

    /**
     * Gets the value as Instant with a fallback.
     */
    public Instant getInstant(String columnName, Instant defaultValue) {
        Instant value = getInstant(columnName);
        return value != null ? value : defaultValue;
    }

    /**
     * Gets the value as Instant using the given pattern.
     */
    public Instant getInstant(String columnName, String pattern) {
        return toInstant(data.get(columnName), pattern);
    }

    /**
     * Gets the value as Instant using a custom converter.
     */
    public Instant getInstant(String columnName, JValueConvertFunction<Instant> converter) {
        return convertColumn(columnName, converter);
    }


    private Integer toInteger(Object value) {
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof String) {
            try { return Integer.parseInt((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Long toLong(Object value) {
        if (value instanceof Number) return ((Number) value).longValue();
        if (value instanceof String) {
            try { return Long.parseLong((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Double toDouble(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value instanceof String) {
            try { return Double.parseDouble((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Float toFloat(Object value) {
        if (value instanceof Number) return ((Number) value).floatValue();
        if (value instanceof String) {
            try { return Float.parseFloat((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Boolean toBoolean(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof String) {
            String str = (String) value;
            if ("true".equalsIgnoreCase(str) || "yes".equalsIgnoreCase(str) || "1".equals(str)) return true;
            if ("false".equalsIgnoreCase(str) || "no".equalsIgnoreCase(str) || "0".equals(str)) return false;
        }
        if (value instanceof Number) return ((Number) value).intValue() != 0;
        return null;
    }

    private Short toShort(Object value) {
        if (value instanceof Number) return ((Number) value).shortValue();
        if (value instanceof String) {
            try { return Short.parseShort((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Byte toByte(Object value) {
        if (value instanceof Number) return ((Number) value).byteValue();
        if (value instanceof String) {
            try { return Byte.parseByte((String) value); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private Date toDate(String value) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(value);
        } catch (Exception e1) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                return sdf.parse(value);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    private <T> T convertColumn(String columnName, JValueConvertFunction<T> converter) {
        return convertValue(data.get(columnName), converter);
    }

    private static <T> T convertValue(Object value, JValueConvertFunction<T> converter) {
        if (value == null || converter == null) {
            return null;
        }
        try {
            return converter.convert(value);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalDate();
        }
        if (value instanceof ZonedDateTime) {
            return ((ZonedDateTime) value).toLocalDate();
        }
        if (value instanceof OffsetDateTime) {
            return ((OffsetDateTime) value).toLocalDate();
        }
        Instant instant = toInstant(value);
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (value instanceof CharSequence) {
            try {
                return LocalDate.parse(value.toString().trim());
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static LocalDate toLocalDate(Object value, String pattern) {
        if (value instanceof CharSequence && hasText(pattern)) {
            try {
                return LocalDate.parse(value.toString().trim(), DateTimeFormatter.ofPattern(pattern));
            } catch (RuntimeException e) {
                return null;
            }
        }
        return toLocalDate(value);
    }

    private static LocalTime toLocalTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalTime) {
            return (LocalTime) value;
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalTime();
        }
        if (value instanceof ZonedDateTime) {
            return ((ZonedDateTime) value).toLocalTime();
        }
        if (value instanceof OffsetDateTime) {
            return ((OffsetDateTime) value).toLocalTime();
        }
        Instant instant = toInstant(value);
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).toLocalTime();
        }
        if (value instanceof CharSequence) {
            try {
                return LocalTime.parse(value.toString().trim());
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static LocalTime toLocalTime(Object value, String pattern) {
        if (value instanceof CharSequence && hasText(pattern)) {
            try {
                return LocalTime.parse(value.toString().trim(), DateTimeFormatter.ofPattern(pattern));
            } catch (RuntimeException e) {
                return null;
            }
        }
        return toLocalTime(value);
    }

    private static LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).atStartOfDay();
        }
        if (value instanceof ZonedDateTime) {
            return ((ZonedDateTime) value).toLocalDateTime();
        }
        if (value instanceof OffsetDateTime) {
            return ((OffsetDateTime) value).toLocalDateTime();
        }
        Instant instant = toInstant(value);
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (value instanceof CharSequence) {
            try {
                return LocalDateTime.parse(value.toString().trim());
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static LocalDateTime toLocalDateTime(Object value, String pattern) {
        if (value instanceof CharSequence && hasText(pattern)) {
            String text = value.toString().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (RuntimeException ignored) {
                try {
                    return LocalDate.parse(text, formatter).atStartOfDay();
                } catch (RuntimeException e) {
                    return null;
                }
            }
        }
        return toLocalDateTime(value);
    }

    private static ZonedDateTime toZonedDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof ZonedDateTime) {
            return (ZonedDateTime) value;
        }
        if (value instanceof OffsetDateTime) {
            return ((OffsetDateTime) value).toZonedDateTime();
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).atZone(ZoneId.systemDefault());
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).atStartOfDay(ZoneId.systemDefault());
        }
        Instant instant = toInstant(value);
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault());
        }
        if (value instanceof CharSequence) {
            try {
                return ZonedDateTime.parse(value.toString().trim());
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static ZonedDateTime toZonedDateTime(Object value, String pattern) {
        if (value instanceof CharSequence && hasText(pattern)) {
            String text = value.toString().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            try {
                return ZonedDateTime.parse(text, formatter);
            } catch (RuntimeException ignored) {
                try {
                    return LocalDateTime.parse(text, formatter).atZone(ZoneId.systemDefault());
                } catch (RuntimeException ignoredToo) {
                    try {
                        return LocalDate.parse(text, formatter).atStartOfDay(ZoneId.systemDefault());
                    } catch (RuntimeException e) {
                        return null;
                    }
                }
            }
        }
        return toZonedDateTime(value);
    }

    private static Instant toInstant(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Instant) {
            return (Instant) value;
        }
        if (value instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) value).toInstant();
        }
        if (value instanceof java.sql.Date) {
            return ((java.sql.Date) value).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant();
        }
        if (value instanceof java.sql.Time) {
            return new Date(((java.sql.Time) value).getTime()).toInstant();
        }
        if (value instanceof Date) {
            return ((Date) value).toInstant();
        }
        if (value instanceof Calendar) {
            return ((Calendar) value).toInstant();
        }
        if (value instanceof ZonedDateTime) {
            return ((ZonedDateTime) value).toInstant();
        }
        if (value instanceof OffsetDateTime) {
            return ((OffsetDateTime) value).toInstant();
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).atZone(ZoneId.systemDefault()).toInstant();
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).atStartOfDay(ZoneId.systemDefault()).toInstant();
        }
        if (value instanceof CharSequence) {
            String text = value.toString().trim();
            try {
                return Instant.parse(text);
            } catch (RuntimeException ignored) {
                try {
                    return LocalDateTime.parse(text).atZone(ZoneId.systemDefault()).toInstant();
                } catch (RuntimeException ignoredToo) {
                    try {
                        return LocalDate.parse(text).atStartOfDay(ZoneId.systemDefault()).toInstant();
                    } catch (RuntimeException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private static Instant toInstant(Object value, String pattern) {
        if (value instanceof CharSequence && hasText(pattern)) {
            String text = value.toString().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            try {
                return Instant.from(formatter.parse(text));
            } catch (RuntimeException ignored) {
                try {
                    return LocalDateTime.parse(text, formatter).atZone(ZoneId.systemDefault()).toInstant();
                } catch (RuntimeException ignoredToo) {
                    try {
                        return LocalDate.parse(text, formatter).atStartOfDay(ZoneId.systemDefault()).toInstant();
                    } catch (RuntimeException e) {
                        return null;
                    }
                }
            }
        }
        return toInstant(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JQuickRow jRow = (JQuickRow) o;
        return data.equals(jRow.data) ;
    }

    @Override
    public int hashCode() {
        int result = data.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "JQuickRow{" + " data=" + data + '}';
    }

    public static List<JQuickRow> toRows(List<?> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
      return JQuickRowOptimizer.toRows(list);
    }
    public static List<JQuickRow> toRowsCopy(List<?> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return JQuickRowOptimizer.toRowsCopy(list);
    }


    /**
     * Converts this row to a map.
     *
     * @return a new map containing all data
     */
    public Map<String, Object> toMap() {
        return new HashMap<>(data);
    }

    /**
     * Converts this row to a bean of the specified class.
     *
     * @param clazz the target class
     * @param <T> the type parameter
     * @return the converted bean, or null if conversion fails
     */
    public <T> T toBean(Class<T> clazz) {
        return JQuickRowToBeanConverter.toBean(this, clazz);
    }
    public static <T> List<T> toBeanList(List<JQuickRow> rows, Class<T> clazz) {
        if (rows == null || rows.isEmpty() || clazz == null) {
            return new ArrayList<>();
        }
        return JQuickRowToBeanConverter.toBeanList(rows, clazz);
    }
    @Deprecated
    public <T> List<T> toBeans(List<JQuickRow> rows, Class<T> clazz) {
        return toBeanList(rows, clazz);
    }
    public static <T> List<T> toBeanList(Class<T> clazz, JQuickRow... rows) {
        if (rows == null || rows.length == 0 || clazz == null) {
            return new ArrayList<>();
        }
        return JQuickRowToBeanConverter.toBeanList(Arrays.asList(rows), clazz);
    }

    /**
     * Gets value as specific type, returns null if type mismatch.
     *
     * @param columnName the column name
     * @param type the expected type
     * @param <T> the type parameter
     * @return the value cast to type T, or null
     */
    @SuppressWarnings("unchecked")
    public <T> T getAs(String columnName, Class<T> type) {
        Object value = data.get(columnName);
        if (value == null) return null;
        if (type.isInstance(value)) return (T) value;
        return null;
    }

    /**
     * Gets the value using a functional converter.
     */
    public <T> T getAs(String columnName, JValueConvertFunction<T> converter) {
        return convertColumn(columnName, converter);
    }

    /**
     * Gets the value using a functional converter with a fallback.
     */
    public <T> T getAs(String columnName, JValueConvertFunction<T> converter, T defaultValue) {
        T value = getAs(columnName, converter);
        return value != null ? value : defaultValue;
    }

    /**
     * 使用 JConsole 打印 JQuickRow 的数据
     * 以表格格式展示单行数据
     */
    public void show() {
        JConsole console = JConsole.initConsoleEnvironment();
        if (data.isEmpty()) {
            console.warn("Empty row (no data)");
            return;
        }
        Map<String, Integer> columnWidths = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String colName = entry.getKey();
            String strValue = entry.getValue() != null ? entry.getValue().toString() : "null";
            int width = Math.max(colName.length(), strValue.length());
            columnWidths.put(colName, Math.min(width, 50)); // 限制最大宽度50
        }
        StringBuilder formatBuilder = new StringBuilder("|");
        for (int width : columnWidths.values()) {
            formatBuilder.append(" %-").append(width).append("s |");
        }
        String rowFormat = formatBuilder.toString();
        StringBuilder separatorBuilder = new StringBuilder("+");
        for (int width : columnWidths.values()) {
            separatorBuilder.append("-").append(repeatChar('-', width)).append("-+");
        }
        String separator = separatorBuilder.toString();
        console.info(separator);
        console.info(String.format(rowFormat, columnWidths.keySet().toArray()));
        console.info(separator);
        Object[] values = new Object[columnWidths.size()];
        int idx = 0;
        for (String colName : columnWidths.keySet()) {
            Object value = data.get(colName);
            String strValue = value != null ? value.toString() : "null";
            int width = columnWidths.get(colName);
            if (strValue.length() > width) {
                strValue = strValue.substring(0, width - 3) + "...";
            }
            values[idx++] = strValue;
        }
        console.info(String.format(rowFormat, values));
        console.info(separator);
    }
    /**
     * 重复字符的辅助方法
     */
    private static String repeatChar(char c, int count) {
        if (count <= 0) return "";
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}

