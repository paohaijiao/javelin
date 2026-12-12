package com.github.paohaijiao.lamda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;


public final class JNumberUtils {

    private JNumberUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }


    /**
     * 求和
     */
    public static <T> int sum(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return list.stream().mapToInt(getter).sum();
    }

    public static <T> int sumNullable(List<T> list, Function<T, Integer> getter) {
        if (isBlank(list)) return 0;
        return list.stream()
                .filter(Objects::nonNull)
                .map(getter)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static <T> int sumIf(List<T> list, Predicate<T> predicate, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return list.stream().filter(predicate).mapToInt(getter).sum();
    }

    public static <T> long countIf(List<T> list, Predicate<T> predicate) {
        if (isBlank(list)) return 0L;
        return list.stream().filter(predicate).count();
    }

    public static <T> int avgIf(List<T> list, Predicate<T> predicate, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return (int) Math.round(list.stream().filter(predicate).mapToInt(getter).average().orElse(0));
    }

    /**
     * 平均值（四舍五入取整）
     */
    public static <T> int avg(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return (int) Math.round(list.stream().mapToInt(getter).average().orElse(0));
    }

    /**
     * 平均值（保留 double 精度）
     */
    public static <T> double avgAsDouble(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0D;
        return list.stream().mapToInt(getter).average().orElse(0);
    }

    /**
     * 最大值（空集合返回 0）
     */
    public static <T> int max(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return list.stream().mapToInt(getter).max().orElse(0);
    }

    /**
     * 最小值（空集合返回 0）
     */
    public static <T> int min(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        return list.stream().mapToInt(getter).min().orElse(0);
    }

    /**
     * 计数（非 null 元素数量）
     */
    public static <T> long count(List<T> list) {
        if (isBlank(list)) return 0L;
        return list.stream().filter(Objects::nonNull).count();
    }

    /**
     * 最大值（返回 OptionalInt，空集合返回 empty）
     */
    public static <T> OptionalInt maxOptional(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return OptionalInt.empty();
        return list.stream().mapToInt(getter).max();
    }

    /**
     * 最小值（返回 OptionalInt）
     */
    public static <T> OptionalInt minOptional(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return OptionalInt.empty();
        return list.stream().mapToInt(getter).min();
    }

    /**
     * 汇总统计信息（count / sum / min / max / average）
     */
    public static <T> IntSummaryStatistics summary(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return new IntSummaryStatistics();
        return list.stream().mapToInt(getter).summaryStatistics();
    }

    /**
     * 分组求和
     *
     * @param classifier 分组 key
     * @param getter     数值字段
     */
    public static <T, K> Map<K, Integer> groupSum(List<T> list, Function<T, K> classifier, ToIntFunction<T> getter) {
        if (isBlank(list)) return Collections.emptyMap();
        return list.stream().filter(Objects::nonNull).collect(Collectors.groupingBy(classifier, Collectors.summingInt(getter)));
    }

    /**
     * 分组求平均（四舍五入取整）
     */
    public static <T, K> Map<K, Integer> groupAvg(List<T> list, Function<T, K> classifier, ToIntFunction<T> getter) {
        if (isBlank(list)) return Collections.emptyMap();
        return list.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        classifier,
                        Collectors.collectingAndThen(Collectors.averagingInt(getter), v -> (int) Math.round(v))
                ));
    }

    /**
     * 分组计数
     */
    public static <T, K> Map<K, Long> groupCount(List<T> list, Function<T, K> classifier) {
        if (isBlank(list)) return Collections.emptyMap();
        return list.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(classifier, Collectors.counting()));
    }

    private static boolean isBlank(Collection<?> list) {
        return list == null || list.isEmpty();
    }

    public static <T> List<Integer> topN(List<T> list, ToIntFunction<T> getter, int n) {
        if (isBlank(list) || n <= 0) return Collections.emptyList();
        return list.stream().mapToInt(getter).boxed()
                .sorted(Comparator.reverseOrder())
                .limit(n)
                .collect(Collectors.toList());
    }

    public static <T> List<Integer> bottomN(List<T> list, ToIntFunction<T> getter, int n) {
        if (isBlank(list) || n <= 0) return Collections.emptyList();
        return list.stream().mapToInt(getter).boxed()
                .sorted()
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * 求和，空参数返回 0
     */
    public static int sum(int... values) {
        if (isEmpty(values)) return 0;
        int result = 0;
        for (int value : values) result += value;
        return result;
    }

    /**
     * 求和（long 精度），空参数返回 0
     */
    public static long sum(long... values) {
        if (isEmpty(values)) return 0L;
        long result = 0L;
        for (long value : values) result += value;
        return result;
    }

    /**
     * 求和（double 精度），空参数返回 0
     */
    public static double sum(double... values) {
        if (isEmpty(values)) return 0D;
        double result = 0D;
        for (double value : values) result += value;
        return result;
    }

    /**
     * 求差：第一个数为被减数，其余依次为减数；空参数返回 0
     * 例：subtract(10, 2, 3) = 5
     */
    public static int subtract(int... values) {
        if (isEmpty(values)) return 0;
        int result = values[0];
        for (int i = 1; i < values.length; i++) result -= values[i];
        return result;
    }

    /**
     * 求差（long 精度），规则同 {@link #subtract(int...)}
     */
    public static long subtract(long... values) {
        if (isEmpty(values)) return 0L;
        long result = values[0];
        for (int i = 1; i < values.length; i++) result -= values[i];
        return result;
    }

    /**
     * 求差（double 精度），规则同 {@link #subtract(int...)}
     */
    public static double subtract(double... values) {
        if (isEmpty(values)) return 0D;
        double result = values[0];
        for (int i = 1; i < values.length; i++) result -= values[i];
        return result;
    }

    /**
     * 求积，空参数返回 1（乘法单位元）
     */
    public static int product(int... values) {
        if (isEmpty(values)) return 1;
        int result = 1;
        for (int value : values) result *= value;
        return result;
    }

    /**
     * 求积（long 精度），空参数返回 1
     */
    public static long product(long... values) {
        if (isEmpty(values)) return 1L;
        long result = 1L;
        for (long value : values) result *= value;
        return result;
    }

    /**
     * 求积（double 精度），空参数返回 1
     */
    public static double product(double... values) {
        if (isEmpty(values)) return 1D;
        double result = 1D;
        for (double value : values) result *= value;
        return result;
    }

    /**
     * 求商：第一个数为被除数，其余依次为除数；空参数返回 1
     * 例：divide(24, 2, 3) = 4，除数为 0 时抛 ArithmeticException
     */
    public static double divide(double... values) {
        if (isEmpty(values)) return 1D;
        double result = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] == 0D) throw new ArithmeticException("除数不能为 0");
            result /= values[i];
        }
        return result;
    }

    /**
     * 求余，除数为 0 时抛 ArithmeticException
     */
    public static int mod(int dividend, int divisor) {
        if (divisor == 0) throw new ArithmeticException("除数不能为 0");
        return dividend % divisor;
    }

    /**
     * 求余（long 精度），除数为 0 时抛 ArithmeticException
     */
    public static long mod(long dividend, long divisor) {
        if (divisor == 0) throw new ArithmeticException("除数不能为 0");
        return dividend % divisor;
    }

    /**
     * 最大值，空参数返回 0
     */
    public static int max(int... values) {
        if (isEmpty(values)) return 0;
        int result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] > result) result = values[i];
        return result;
    }

    /**
     * 最大值（long 精度），空参数返回 0
     */
    public static long max(long... values) {
        if (isEmpty(values)) return 0L;
        long result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] > result) result = values[i];
        return result;
    }

    /**
     * 最大值（double 精度），空参数返回 0
     */
    public static double max(double... values) {
        if (isEmpty(values)) return 0D;
        double result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] > result) result = values[i];
        return result;
    }

    /**
     * 最小值，空参数返回 0
     */
    public static int min(int... values) {
        if (isEmpty(values)) return 0;
        int result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] < result) result = values[i];
        return result;
    }

    /**
     * 最小值（long 精度），空参数返回 0
     */
    public static long min(long... values) {
        if (isEmpty(values)) return 0L;
        long result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] < result) result = values[i];
        return result;
    }

    /**
     * 最小值（double 精度），空参数返回 0
     */
    public static double min(double... values) {
        if (isEmpty(values)) return 0D;
        double result = values[0];
        for (int i = 1; i < values.length; i++) if (values[i] < result) result = values[i];
        return result;
    }

    /**
     * 绝对值
     */
    public static int abs(int value) {
        return Math.abs(value);
    }

    /**
     * 绝对值（long 精度）
     */
    public static long abs(long value) {
        return Math.abs(value);
    }

    /**
     * 绝对值（double 精度）
     */
    public static double abs(double value) {
        return Math.abs(value);
    }

    /**
     * 幂运算，负指数返回 0（仅支持整数指数）
     */
    public static long pow(long base, int exponent) {
        if (exponent < 0) return 0L;
        long result = 1L;
        for (int i = 0; i < exponent; i++) result *= base;
        return result;
    }

    /**
     * 幂运算，支持负指数
     */
    public static double pow(double base, int exponent) {
        return Math.pow(base, exponent);
    }

    /**
     * 四舍五入保留指定小数位（HALF_UP）
     */
    public static double round(double value, int scale) {
        if (scale < 0) throw new IllegalArgumentException("小数位数不能为负数");
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 将数值限制在 [min, max] 区间内
     */
    public static int clamp(int value, int min, int max) {
        if (min > max) throw new IllegalArgumentException("min 不能大于 max");
        return Math.max(min, Math.min(max, value));
    }

    /**
     * 将数值限制在 [min, max] 区间内（double 精度）
     */
    public static double clamp(double value, double min, double max) {
        if (min > max) throw new IllegalArgumentException("min 不能大于 max");
        return Math.max(min, Math.min(max, value));
    }

    private static boolean isEmpty(int[] values) {
        return values == null || values.length == 0;
    }

    private static boolean isEmpty(long[] values) {
        return values == null || values.length == 0;
    }

    private static boolean isEmpty(double[] values) {
        return values == null || values.length == 0;
    }

    /**
     * 求和（long 精度），自动忽略 null 元素
     */
    public static <T> long sumAsLong(List<T> list, ToLongFunction<T> getter) {
        if (isBlank(list)) return 0L;
        return list.stream().filter(Objects::nonNull).mapToLong(getter).sum();
    }

    /**
     * 求和（double 精度），自动忽略 null 元素
     */
    public static <T> double sumAsDouble(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 0D;
        return list.stream().filter(Objects::nonNull).mapToDouble(getter).sum();
    }

    /**
     * 集合求差：第一个非 null 元素为被减数，其余依次为减数；空集合返回 0
     */
    public static <T> int subtract(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        int result = 0;
        boolean first = true;
        for (T item : list) {
            if (item == null) continue;
            int value = getter.applyAsInt(item);
            if (first) {
                result = value;
                first = false;
            } else {
                result -= value;
            }
        }
        return result;
    }

    /**
     * 集合求差（long 精度），规则同 {@link #subtract(List, ToIntFunction)}
     */
    public static <T> long subtractAsLong(List<T> list, ToLongFunction<T> getter) {
        if (isBlank(list)) return 0L;
        long result = 0L;
        boolean first = true;
        for (T item : list) {
            if (item == null) continue;
            long value = getter.applyAsLong(item);
            if (first) {
                result = value;
                first = false;
            } else {
                result -= value;
            }
        }
        return result;
    }

    /**
     * 集合求差（double 精度），规则同 {@link #subtract(List, ToIntFunction)}
     */
    public static <T> double subtractAsDouble(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 0D;
        double result = 0D;
        boolean first = true;
        for (T item : list) {
            if (item == null) continue;
            double value = getter.applyAsDouble(item);
            if (first) {
                result = value;
                first = false;
            } else {
                result -= value;
            }
        }
        return result;
    }

    /**
     * 集合求积，空集合返回 1，自动忽略 null 元素
     */
    public static <T> int product(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 1;
        int result = 1;
        for (T item : list) if (item != null) result *= getter.applyAsInt(item);
        return result;
    }

    /**
     * 集合求积（long 精度），空集合返回 1
     */
    public static <T> long productAsLong(List<T> list, ToLongFunction<T> getter) {
        if (isBlank(list)) return 1L;
        long result = 1L;
        for (T item : list) if (item != null) result *= getter.applyAsLong(item);
        return result;
    }

    /**
     * 集合求积（double 精度），空集合返回 1
     */
    public static <T> double productAsDouble(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 1D;
        double result = 1D;
        for (T item : list) if (item != null) result *= getter.applyAsDouble(item);
        return result;
    }

    /**
     * 集合求商：第一个非 null 元素为被除数，其余依次为除数；除数为 0 时抛 ArithmeticException
     */
    public static <T> double divide(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 1D;
        double result = 1D;
        boolean first = true;
        for (T item : list) {
            if (item == null) continue;
            double value = getter.applyAsDouble(item);
            if (first) {
                result = value;
                first = false;
            } else {
                if (value == 0D) throw new ArithmeticException("除数不能为 0");
                result /= value;
            }
        }
        return result;
    }

    /**
     * 集合求积（元素或取值为 null 时跳过），空集合返回 1
     */
    public static <T> int productNullable(List<T> list, Function<T, Integer> getter) {
        if (isBlank(list)) return 1;
        int result = 1;
        for (T item : list) {
            if (item == null) continue;
            Integer value = getter.apply(item);
            if (value != null) result *= value;
        }
        return result;
    }

    /**
     * 集合求差（元素或取值为 null 时跳过），空集合返回 0
     */
    public static <T> int subtractNullable(List<T> list, Function<T, Integer> getter) {
        if (isBlank(list)) return 0;
        int result = 0;
        boolean first = true;
        for (T item : list) {
            if (item == null) continue;
            Integer value = getter.apply(item);
            if (value == null) continue;
            if (first) {
                result = value;
                first = false;
            } else {
                result -= value;
            }
        }
        return result;
    }

    /**
     * 按条件求积
     */
    public static <T> int productIf(List<T> list, Predicate<T> predicate, ToIntFunction<T> getter) {
        if (isBlank(list)) return 1;
        int result = 1;
        for (T item : list) {
            if (item != null && predicate.test(item)) result *= getter.applyAsInt(item);
        }
        return result;
    }

    /**
     * 按条件求差
     */
    public static <T> int subtractIf(List<T> list, Predicate<T> predicate, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        int result = 0;
        boolean first = true;
        for (T item : list) {
            if (item == null || !predicate.test(item)) continue;
            int value = getter.applyAsInt(item);
            if (first) {
                result = value;
                first = false;
            } else {
                result -= value;
            }
        }
        return result;
    }

    /**
     * 极差（最大值 - 最小值），空集合返回 0
     */
    public static <T> int range(List<T> list, ToIntFunction<T> getter) {
        if (isBlank(list)) return 0;
        IntSummaryStatistics stats = list.stream().filter(Objects::nonNull).mapToInt(getter).summaryStatistics();
        return stats.getCount() == 0 ? 0 : stats.getMax() - stats.getMin();
    }

    /**
     * 极差（long 精度）
     */
    public static <T> long rangeAsLong(List<T> list, ToLongFunction<T> getter) {
        if (isBlank(list)) return 0L;
        LongSummaryStatistics stats = list.stream().filter(Objects::nonNull).mapToLong(getter).summaryStatistics();
        return stats.getCount() == 0 ? 0L : stats.getMax() - stats.getMin();
    }

    /**
     * 极差（double 精度）
     */
    public static <T> double rangeAsDouble(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 0D;
        DoubleSummaryStatistics stats = list.stream().filter(Objects::nonNull).mapToDouble(getter).summaryStatistics();
        return stats.getCount() == 0 ? 0D : stats.getMax() - stats.getMin();
    }

    /**
     * 中位数，空集合返回 0
     */
    public static <T> double median(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 0D;
        double[] values = list.stream().filter(Objects::nonNull).mapToDouble(getter).sorted().toArray();
        int size = values.length;
        if (size == 0) return 0D;
        return size % 2 == 1 ? values[size / 2] : (values[size / 2 - 1] + values[size / 2]) / 2D;
    }

    /**
     * 总体方差，空集合返回 0
     */
    public static <T> double variance(List<T> list, ToDoubleFunction<T> getter) {
        if (isBlank(list)) return 0D;
        DoubleSummaryStatistics stats = list.stream().filter(Objects::nonNull).mapToDouble(getter).summaryStatistics();
        if (stats.getCount() == 0) return 0D;
        double mean = stats.getAverage();
        double total = 0D;
        for (T item : list) {
            if (item == null) continue;
            double diff = getter.applyAsDouble(item) - mean;
            total += diff * diff;
        }
        return total / stats.getCount();
    }

    /**
     * 总体标准差，空集合返回 0
     */
    public static <T> double stdDev(List<T> list, ToDoubleFunction<T> getter) {
        return Math.sqrt(variance(list, getter));
    }

    /**
     * 分组求积
     */
    public static <T, K> Map<K, Integer> groupProduct(List<T> list, Function<T, K> classifier, ToIntFunction<T> getter) {
        if (isBlank(list)) return Collections.emptyMap();
        return list.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(classifier,
                        Collectors.reducing(1, item -> getter.applyAsInt(item), (a, b) -> a * b)));
    }


    public static <T> double sumField(List<T> list, Function<? super T, ? extends Number> getter) {
        Objects.requireNonNull(getter, "getter must not be null");
        if (isBlank(list)) return 0D;
        return list.stream().filter(Objects::nonNull)
                .mapToDouble(item -> numberValue(getter.apply(item))).sum();
    }

    public static <T> double avgField(List<T> list, Function<? super T, ? extends Number> getter) {
        Objects.requireNonNull(getter, "getter must not be null");
        if (isBlank(list)) return 0D;
        return list.stream().filter(Objects::nonNull)
                .mapToDouble(item -> numberValue(getter.apply(item))).average().orElse(0D);
    }

    public static <T> T maxField(List<T> list, Function<? super T, ? extends Number> getter) {
        return extremeField(list, getter, true);
    }

    public static <T> T minField(List<T> list, Function<? super T, ? extends Number> getter) {
        return extremeField(list, getter, false);
    }

    public static <T, R> R computeField(List<T> list, Function<? super T, ? extends R> getter, R identity, BinaryOperator<R> accumulator) {
        Objects.requireNonNull(getter, "getter must not be null");
        Objects.requireNonNull(accumulator, "accumulator must not be null");
        if (isBlank(list)) return identity;
        return list.stream().filter(Objects::nonNull).<R>map(getter).reduce(identity, accumulator);
    }

    private static <T> T extremeField(List<T> list, Function<? super T, ? extends Number> getter, boolean max) {
        Objects.requireNonNull(getter, "getter must not be null");
        if (isBlank(list)) return null;
        return list.stream().filter(Objects::nonNull)
                .filter(item -> getter.apply(item) != null)
                .min((a, b) -> {
                    double av = numberValue(getter.apply(a));
                    double bv = numberValue(getter.apply(b));
                    return max ? Double.compare(bv, av) : Double.compare(av, bv);
                }).orElse(null);
    }

    private static double numberValue(Number value) {
        return value == null ? 0D : value.doubleValue();
    }
}
