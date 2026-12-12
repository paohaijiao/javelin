package com.github.paohaijiao.yoy;

import com.github.paohaijiao.function.JBiConsumer;
import com.github.paohaijiao.yoy.enums.JTimeGranularity;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.temporal.Temporal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class JYoYCalculator {

    private JYoYCalculator() {
        throw new UnsupportedOperationException("utility class must not be instantiated");
    }


    /**
     * 环比，数据对象需实现 JGrowthRateData。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateChainRatio(List<D> dataList) {
        return calculateChainRatio(dataList, (Function<? super D, Double>) null);
    }

    /**
     * 环比，对比期不存在时用 defaultFunction 初始化增长率。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateChainRatio(List<D> dataList, Function<? super D, Double> defaultFunction) {
        return calculateChainRatio(dataList, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 环比，使用自定义公式计算增长率。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateChainRatio(List<D> dataList, JGrowthRateFormula formula) {
        return calculateChainRatio(dataList, (Function<? super D, Double>) null, formula);
    }

    /**
     * 环比，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateChainRatio(List<D> dataList, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return calculate(dataList, data -> data.getTimePoint(), data -> data.getValue(), data -> data.getGranularity(), (data, rate) -> data.setGrowthRate(rate), false, defaultFunction, formula);
    }

    /**
     * 同比，数据对象需实现 JGrowthRateData。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateYearOverYearRatio(List<D> dataList) {
        return calculateYearOverYearRatio(dataList, (Function<? super D, Double>) null);
    }

    /**
     * 同比，对比期不存在时用 defaultFunction 初始化增长率。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, Double> defaultFunction) {
        return calculateYearOverYearRatio(dataList, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 同比，使用自定义公式计算增长率。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateYearOverYearRatio(List<D> dataList, JGrowthRateFormula formula) {
        return calculateYearOverYearRatio(dataList, (Function<? super D, Double>) null, formula);
    }

    /**
     * 同比，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return calculate(dataList, data -> data.getTimePoint(), data -> data.getValue(), data -> data.getGranularity(), (data, rate) -> data.setGrowthRate(rate), true, defaultFunction, formula);
    }


    /**
     * 环比：时间、数值、粒度 getter + 增长率 setter。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 环比：对比期不存在时用 defaultFunction 初始化增长率。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 环比：自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 环比：自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return calculate(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, false, defaultFunction, formula);
    }

    /**
     * 同比：时间、数值、粒度 getter + 增长率 setter。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 同比：对比期不存在时用 defaultFunction 初始化增长率。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 同比：自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 同比：自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return calculate(dataList, timeGetter, valueGetter, granularityGetter, rateSetter, true, defaultFunction, formula);
    }

    /**
     * 环比：整批共用一个粒度，省去 granularityGetter。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 环比：固定粒度，带 defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 环比：固定粒度，自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 环比：固定粒度，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        Objects.requireNonNull(granularity, "granularity must not be null");
        return calculateChainRatio(dataList, timeGetter, valueGetter, d -> granularity, rateSetter, defaultFunction, formula);
    }

    /**
     * 同比：整批共用一个粒度，省去 granularityGetter。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 同比：固定粒度，带 defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 同比：固定粒度，自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, granularity, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 同比：固定粒度，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JTimeGranularity granularity, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        Objects.requireNonNull(granularity, "granularity must not be null");
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, d -> granularity, rateSetter, defaultFunction, formula);
    }

    /**
     * 环比：粒度由时间点自动推断。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 环比：自动推断粒度，带 defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 环比：自动推断粒度，自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateChainRatio(dataList, timeGetter, valueGetter, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 环比：自动推断粒度，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateChainRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        Objects.requireNonNull(timeGetter, "timeGetter must not be null");
        return calculateChainRatio(dataList, timeGetter, valueGetter, d -> JTimeGranularityUtils.detectGranularity(timeGetter.apply(d)), rateSetter, defaultFunction, formula);
    }

    /**
     * 同比：粒度由时间点自动推断。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, rateSetter, (Function<? super D, Double>) null);
    }

    /**
     * 同比：自动推断粒度，带 defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, rateSetter, defaultFunction, JGrowthRateFormula.STANDARD);
    }

    /**
     * 同比：自动推断粒度，自定义公式。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, JGrowthRateFormula formula) {
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, rateSetter, (Function<? super D, Double>) null, formula);
    }

    /**
     * 同比：自动推断粒度，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D> List<D> calculateYearOverYearRatio(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, JBiConsumer<? super D, Double> rateSetter, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        Objects.requireNonNull(timeGetter, "timeGetter must not be null");
        return calculateYearOverYearRatio(dataList, timeGetter, valueGetter, d -> JTimeGranularityUtils.detectGranularity(timeGetter.apply(d)), rateSetter, defaultFunction, formula);
    }


    /**
     * 返回环比计算函数。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateChainRatioFn() {
        return dataList -> calculateChainRatio(dataList);
    }

    /**
     * 返回环比计算函数，使用自定义公式。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateChainRatioFn(JGrowthRateFormula formula) {
        return dataList -> calculateChainRatio(dataList, formula);
    }

    /**
     * 返回环比计算函数，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateChainRatioFn(Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return dataList -> calculateChainRatio(dataList, defaultFunction, formula);
    }

    /**
     * 返回同比计算函数。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateYearOverYearRatioFn() {
        return dataList -> calculateYearOverYearRatio(dataList);
    }

    /**
     * 返回同比计算函数，使用自定义公式。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateYearOverYearRatioFn(JGrowthRateFormula formula) {
        return dataList -> calculateYearOverYearRatio(dataList, formula);
    }

    /**
     * 返回同比计算函数，自定义公式 + defaultFunction。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, List<D>> calculateYearOverYearRatioFn(Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        return dataList -> calculateYearOverYearRatio(dataList, defaultFunction, formula);
    }


    private static <T extends Temporal, D> List<D> calculate(List<D> dataList, Function<? super D, ? extends T> timeGetter, Function<? super D, ? extends Number> valueGetter, Function<? super D, JTimeGranularity> granularityGetter, JBiConsumer<? super D, Double> rateSetter, boolean yearOverYear, Function<? super D, Double> defaultFunction, JGrowthRateFormula formula) {
        Objects.requireNonNull(timeGetter, "timeGetter must not be null");
        Objects.requireNonNull(valueGetter, "valueGetter must not be null");
        Objects.requireNonNull(granularityGetter, "granularityGetter must not be null");
        Objects.requireNonNull(rateSetter, "rateSetter must not be null");
        JGrowthRateFormula effectiveFormula = formula == null ? JGrowthRateFormula.STANDARD : formula;
        if (dataList == null || dataList.isEmpty()) {
            return dataList;
        }
        Map<JTimeGranularity, List<D>> grouped = new LinkedHashMap<JTimeGranularity, List<D>>();
        for (D item : dataList) {
            if (item == null) continue;
            JTimeGranularity granularity = granularityGetter.apply(item);
            if (granularity == null) continue;
            List<D> bucket = grouped.get(granularity);
            if (bucket == null) {
                bucket = new ArrayList<D>();
                grouped.put(granularity, bucket);
            }
            bucket.add(item);
        }

        for (Map.Entry<JTimeGranularity, List<D>> entry : grouped.entrySet()) {
            JTimeGranularity granularity = entry.getKey();
            Map<String, D> timeKeyMap = new LinkedHashMap<String, D>();
            for (D item : entry.getValue()) {
                T time = timeGetter.apply(item);
                if (time != null) {
                    timeKeyMap.put(JTimeGranularityUtils.getTimeKey(time, granularity), item);
                }
            }
            for (D current : entry.getValue()) {
                T time = timeGetter.apply(current);
                Double rate = null;
                if (time != null) {
                    T previousTime = yearOverYear ? getPreviousYearTime(time, granularity) : JTimeGranularityUtils.getPreviousTimePoint(time, granularity);
                    D previous = timeKeyMap.get(JTimeGranularityUtils.getTimeKey(previousTime, granularity));
                    rate = calculateGrowthRate(effectiveFormula, numberValue(valueGetter.apply(current)), previous == null ? null : numberValue(valueGetter.apply(previous)));
                }
                // 对比期不存在或上期为 0 时，用 defaultFunction 初始化增长率
                if (rate == null && defaultFunction != null) {
                    rate = defaultFunction.apply(current);
                }
                rateSetter.accept(current, rate);
            }
        }
        return dataList;
    }

    /**
     * 获取去年同期时间点。
     */
    @SuppressWarnings("unchecked")
    private static <T extends Temporal> T getPreviousYearTime(T current, JTimeGranularity granularity) {
        switch (granularity) {
            case DAILY:
            case WEEKLY:
                return (T) ((LocalDate) current).minusYears(1);
            case MONTHLY:
                if (current instanceof YearMonth) {
                    return (T) ((YearMonth) current).minusYears(1);
                }
                return (T) ((LocalDate) current).minusYears(1);
            case QUARTERLY:
                if (current instanceof LocalDate) {
                    return (T) ((LocalDate) current).minusYears(1);
                } else if (current instanceof YearMonth) {
                    return (T) ((YearMonth) current).minusYears(1);
                }
                throw new IllegalArgumentException("不支持的季度类型: " + current.getClass());
            case YEARLY:
                if (current instanceof Year) {
                    return (T) ((Year) current).minusYears(1);
                }
                return (T) ((LocalDate) current).minusYears(1);
            default:
                throw new IllegalArgumentException("不支持的粒度类型: " + granularity);
        }
    }

    /**
     * 调用公式计算增长率，上期为 null 或 0 时不调用公式。
     */
    private static Double calculateGrowthRate(JGrowthRateFormula formula, Double current, Double previous) {
        if (current == null || previous == null || previous == 0.0) {
            return null;
        }
        return formula.apply(current, previous);
    }

    private static double numberValue(Number value) {
        return value == null ? 0D : value.doubleValue();
    }

    /**
     * 格式化结果。
     */
    public static <T extends Temporal, D extends JGrowthRateData<T>> Function<List<D>, String> formatResults() {
        return results -> results.stream()
                .map(data -> {
                    String rate = data.getGrowthRate() == null ? "N/A" : String.format("%.2f%%", data.getGrowthRate());
                    return String.format("%s[%s]: %.2f → %s", data.getTimePoint(), data.getGranularity(), data.getValue(), rate);
                }).collect(Collectors.joining("\n"));
    }
}
