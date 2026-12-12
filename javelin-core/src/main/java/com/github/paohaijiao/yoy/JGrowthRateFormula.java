package com.github.paohaijiao.yoy;

/**
 * 增长率计算公式，自定义当前值与对比期值如何算出增长率。
 */
@FunctionalInterface
public interface JGrowthRateFormula {

    /**
     * 计算增长率。
     */
    Double apply(Double current, Double previous);

    /**
     * 标准公式：(current - previous) / previous * 100
     */
    JGrowthRateFormula STANDARD = (current, previous) -> (current - previous) / previous * 100;
}
