package fin;

import com.github.paohaijiao.yoy.JGrowthRateFormula;
import com.github.paohaijiao.yoy.JYoYCalculator;
import com.github.paohaijiao.yoy.enums.JTimeGranularity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class JYoYCalculatorTest {

    @Test
    void testInterfaceModeChainRatio() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 200.0));
        data.add(new MonthlyData(2024, 3, 300.0));

        JYoYCalculator.calculateChainRatio(data);

        assertNull(data.get(0).getGrowthRate(), "首期无上期，增长率为 null");
        assertEquals(100.0, data.get(1).getGrowthRate(), 0.0001);
        assertEquals(50.0, data.get(2).getGrowthRate(), 0.0001);
    }

    @Test
    void testInterfaceModeYearOverYear() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2023, 5, 100.0));
        data.add(new MonthlyData(2024, 5, 125.0));
        JYoYCalculator.calculateYearOverYearRatio(data);
        assertNull(data.get(0).getGrowthRate(), "去年同期不存在");
        assertEquals(25.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceMode() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 150.0));
        data.add(new Sale(YearMonth.of(2024, 3), 120.0));
        JYoYCalculator.calculateChainRatio(data, Sale::getMonth, Sale::getAmount, sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate);
        assertNull(data.get(0).getGrowthRate());
        assertEquals(50.0, data.get(1).getGrowthRate(), 0.0001);
        assertEquals(-20.0, data.get(2).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceModeWithFixedGranularity() {
        List<DaySale> data = new ArrayList<>();
        data.add(new DaySale(LocalDate.of(2024, 1, 1), 100.0));
        data.add(new DaySale(LocalDate.of(2024, 1, 2), 80.0));
        JYoYCalculator.calculateChainRatio(
                data,
                DaySale::getDay,
                DaySale::getAmount,
                JTimeGranularity.DAILY,
                DaySale::setGrowthRate);

        assertNull(data.get(0).getGrowthRate());
        assertEquals(-20.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceModeAutoDetectGranularity() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 200.0));
        JYoYCalculator.calculateChainRatio(data, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate);
        assertEquals(100.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceYearOverYear() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2023, 3), 200.0));
        data.add(new Sale(YearMonth.of(2024, 3), 250.0));

        JYoYCalculator.calculateYearOverYearRatio(
                data, Sale::getMonth, Sale::getAmount,
                JTimeGranularity.MONTHLY, Sale::setGrowthRate);

        assertNull(data.get(0).getGrowthRate());
        assertEquals(25.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testEmptyAndNullInputs() {
        List<MonthlyData> empty = Collections.emptyList();
        assertSame(empty, JYoYCalculator.calculateChainRatio(empty));
        assertSame(empty, JYoYCalculator.calculateYearOverYearRatio(empty));

        // 上期为 0 时增长率为 null，不抛 ArithmeticException
        List<MonthlyData> zero = new ArrayList<>();
        zero.add(new MonthlyData(2024, 1, 0.0));
        zero.add(new MonthlyData(2024, 2, 100.0));
        JYoYCalculator.calculateChainRatio(zero);
        assertEquals(100.0, zero.get(1).getValue(), 0.0001);
        assertNull(zero.get(1).getGrowthRate());
    }

    @Test
    void testMixedGranularity() {
        List<MonthlyData> monthly = new ArrayList<>();
        monthly.add(new MonthlyData(2024, 1, 100.0));
        monthly.add(new MonthlyData(2024, 2, 200.0));
        JYoYCalculator.calculateChainRatio(monthly);
        assertEquals(100.0, monthly.get(1).getGrowthRate(), 0.0001);

        List<YearlyData> yearly = new ArrayList<>();
        yearly.add(new YearlyData(2023, 100.0));
        yearly.add(new YearlyData(2024, 150.0));
        JYoYCalculator.calculateYearOverYearRatio(yearly);
        assertEquals(50.0, yearly.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testDefaultFunctionInterfaceMode() {
        // 首期无对比数据，defaultFunction 用当前值初始化增长率
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 200.0));

        JYoYCalculator.calculateChainRatio(data, item -> 0.0);

        assertEquals(0.0, data.get(0).getGrowthRate(), 0.0001);
        assertEquals(100.0, data.get(1).getGrowthRate(), 0.0001); // 正常计算，不用默认值
    }

    @Test
    void testDefaultFunctionFieldReferenceMode() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 150.0));

        AtomicInteger calls = new AtomicInteger();
        JYoYCalculator.calculateChainRatio(
                data, Sale::getMonth, Sale::getAmount,
                JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                sale -> {
                    calls.incrementAndGet();
                    return 0.0;
                });

        assertEquals(1, calls.get(), "只对无对比期的首条调用 defaultFunction");
        assertEquals(0.0, data.get(0).getGrowthRate(), 0.0001);
        assertEquals(50.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testDefaultFunctionYearOverYear() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 3), 250.0)); // 无去年同期

        JYoYCalculator.calculateYearOverYearRatio(
                data, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
                sale -> sale.getAmount() / 10);

        assertEquals(25.0, data.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testInterfaceModeYearOverYearWithDefault() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 5, 125.0)); // 无去年同期
        data.add(new MonthlyData(2023, 5, 100.0));
        JYoYCalculator.calculateYearOverYearRatio(data);
        assertEquals(25.0, data.get(0).getGrowthRate(), 0.0001);
        List<MonthlyData> only = new ArrayList<>();
        only.add(new MonthlyData(2024, 5, 125.0));
        JYoYCalculator.calculateYearOverYearRatio(only, item -> -1.0);
        assertEquals(-1.0, only.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceFullYearOverYearWithDefault() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 3), 250.0)); // 无去年同期

        JYoYCalculator.calculateYearOverYearRatio(
                data, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                sale -> 12.5);

        assertEquals(12.5, data.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceChainWithDefaultAndFullGranularity() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 150.0));

        JYoYCalculator.calculateChainRatio(
                data, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                sale -> 7.0);

        assertEquals(7.0, data.get(0).getGrowthRate(), 0.0001);
        assertEquals(50.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceAutoDetectYearOverYear() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2023, 6), 100.0));
        data.add(new Sale(YearMonth.of(2024, 6), 125.0));

        // 自动推断粒度版同比（无 defaultFunction）
        JYoYCalculator.calculateYearOverYearRatio(
                data, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate);

        assertNull(data.get(0).getGrowthRate());
        assertEquals(25.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFnEntries() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 200.0));

        Function<List<MonthlyData>, List<MonthlyData>> chainFn = JYoYCalculator.calculateChainRatioFn();
        List<MonthlyData> chainResult = chainFn.apply(data);
        assertEquals(100.0, chainResult.get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> yoyData = new ArrayList<>();
        yoyData.add(new MonthlyData(2023, 7, 100.0));
        yoyData.add(new MonthlyData(2024, 7, 110.0));
        Function<List<MonthlyData>, List<MonthlyData>> yoyFn = JYoYCalculator.calculateYearOverYearRatioFn();
        assertEquals(10.0, yoyFn.apply(yoyData).get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testFormatResults() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 150.0));
        JYoYCalculator.calculateChainRatio(data);

        String formatted = JYoYCalculator.<YearMonth, MonthlyData>formatResults().apply(data);
        assertTrue(formatted.contains("N/A"));
        assertTrue(formatted.contains("50.00%"));
        assertEquals(2, formatted.split("\n").length);
    }

    @Test
    void testAllGranularities() {
        // DAILY
        List<DailyData> daily = new ArrayList<>();
        daily.add(new DailyData(LocalDate.of(2024, 1, 1), 100.0));
        daily.add(new DailyData(LocalDate.of(2024, 1, 2), 120.0));
        JYoYCalculator.calculateChainRatio(daily);
        assertEquals(20.0, daily.get(1).getGrowthRate(), 0.0001);

        // QUARTERLY：2023-Q1 → 2023-Q2
        List<QuarterlyData> quarterly = new ArrayList<>();
        quarterly.add(new QuarterlyData(2023, 1, 100.0));
        quarterly.add(new QuarterlyData(2023, 2, 150.0));
        JYoYCalculator.calculateChainRatio(quarterly);
        assertEquals(50.0, quarterly.get(1).getGrowthRate(), 0.0001);

        // WEEKLY：固定粒度
        List<DaySale> weekly = new ArrayList<>();
        weekly.add(new DaySale(LocalDate.of(2024, 1, 1), 100.0));
        weekly.add(new DaySale(LocalDate.of(2024, 1, 8), 125.0));
        JYoYCalculator.calculateChainRatio(
                weekly, DaySale::getDay, DaySale::getAmount,
                JTimeGranularity.WEEKLY, DaySale::setGrowthRate);
        assertEquals(25.0, weekly.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testNullItemsAndMissingValues() {
        List<Sale> data = new ArrayList<>();
        data.add(null); // null 元素被跳过
        data.add(new Sale(YearMonth.of(2024, 1), null)); // value 为 null
        data.add(new Sale(YearMonth.of(2024, 2), 100.0)); // 上期为 null → 算不出

        JYoYCalculator.calculateChainRatio(
                data, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate);

        assertNull(data.get(1).getGrowthRate());
        assertNull(data.get(2).getGrowthRate());

        // null list 与 null 上期加 defaultFunction
        assertNull(JYoYCalculator.calculateChainRatio((List<MonthlyData>) null));
        List<MonthlyData> withDefault = new ArrayList<>();
        withDefault.add(new MonthlyData(2024, 2, 100.0));
        JYoYCalculator.calculateChainRatio(withDefault, item -> 3.0);
        assertEquals(3.0, withDefault.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testInterfaceModeCustomFormula() {
        assertEquals(25.0, JGrowthRateFormula.STANDARD.apply(125.0, 100.0), 0.0001);

        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 150.0));
        JYoYCalculator.calculateChainRatio(data, (current, previous) -> current - previous);
        assertNull(data.get(0).getGrowthRate());
        assertEquals(50.0, data.get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> withDefault = new ArrayList<>();
        withDefault.add(new MonthlyData(2024, 1, 100.0));
        withDefault.add(new MonthlyData(2024, 2, 150.0));
        JYoYCalculator.calculateChainRatio(withDefault, item -> -1.0, (current, previous) -> current - previous);
        assertEquals(-1.0, withDefault.get(0).getGrowthRate(), 0.0001);
        assertEquals(50.0, withDefault.get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> yoy = new ArrayList<>();
        yoy.add(new MonthlyData(2023, 5, 100.0));
        yoy.add(new MonthlyData(2024, 5, 125.0));
        JYoYCalculator.calculateYearOverYearRatio(yoy, (current, previous) -> current - previous);
        assertNull(yoy.get(0).getGrowthRate());
        assertEquals(25.0, yoy.get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> yoyDefault = new ArrayList<>();
        yoyDefault.add(new MonthlyData(2024, 5, 125.0));
        JYoYCalculator.calculateYearOverYearRatio(yoyDefault, item -> -3.0, (current, previous) -> current - previous);
        assertEquals(-3.0, yoyDefault.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testFieldReferenceFullCustomFormula() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 150.0));
        AtomicInteger calls = new AtomicInteger();
        JYoYCalculator.calculateChainRatio(
                data, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                (current, previous) -> {
                    calls.incrementAndGet();
                    return current - previous;
                });
        assertNull(data.get(0).getGrowthRate());
        assertEquals(50.0, data.get(1).getGrowthRate(), 0.0001);
        assertEquals(1, calls.get(), "公式只在对比期存在时调用");

        List<Sale> withDefault = new ArrayList<>();
        withDefault.add(new Sale(YearMonth.of(2024, 1), 100.0));
        withDefault.add(new Sale(YearMonth.of(2024, 2), 150.0));
        JYoYCalculator.calculateChainRatio(
                withDefault, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                sale -> -2.0,
                (current, previous) -> (current - previous) * 2);
        assertEquals(-2.0, withDefault.get(0).getGrowthRate(), 0.0001);
        assertEquals(100.0, withDefault.get(1).getGrowthRate(), 0.0001);

        List<Sale> yoy = new ArrayList<>();
        yoy.add(new Sale(YearMonth.of(2023, 3), 200.0));
        yoy.add(new Sale(YearMonth.of(2024, 3), 250.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoy, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                (current, previous) -> current - previous);
        assertNull(yoy.get(0).getGrowthRate());
        assertEquals(50.0, yoy.get(1).getGrowthRate(), 0.0001);

        List<Sale> yoyDefault = new ArrayList<>();
        yoyDefault.add(new Sale(YearMonth.of(2024, 3), 250.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoyDefault, Sale::getMonth, Sale::getAmount,
                sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
                sale -> 12.5,
                (current, previous) -> current / previous);
        assertEquals(12.5, yoyDefault.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testFixedGranularityCustomFormula() {
        List<DaySale> data = new ArrayList<>();
        data.add(new DaySale(LocalDate.of(2024, 1, 1), 100.0));
        data.add(new DaySale(LocalDate.of(2024, 1, 2), 80.0));
        JYoYCalculator.calculateChainRatio(
                data, DaySale::getDay, DaySale::getAmount,
                JTimeGranularity.DAILY, DaySale::setGrowthRate,
                (current, previous) -> current / previous);
        assertNull(data.get(0).getGrowthRate());
        assertEquals(0.8, data.get(1).getGrowthRate(), 0.0001);

        List<DaySale> withDefault = new ArrayList<>();
        withDefault.add(new DaySale(LocalDate.of(2024, 1, 1), 100.0));
        withDefault.add(new DaySale(LocalDate.of(2024, 1, 2), 80.0));
        JYoYCalculator.calculateChainRatio(
                withDefault, DaySale::getDay, DaySale::getAmount,
                JTimeGranularity.DAILY, DaySale::setGrowthRate,
                sale -> 2.0,
                (current, previous) -> current - previous);
        assertEquals(2.0, withDefault.get(0).getGrowthRate(), 0.0001);
        assertEquals(-20.0, withDefault.get(1).getGrowthRate(), 0.0001);

        List<DaySale> yoy = new ArrayList<>();
        yoy.add(new DaySale(LocalDate.of(2023, 1, 1), 100.0));
        yoy.add(new DaySale(LocalDate.of(2024, 1, 1), 125.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoy, DaySale::getDay, DaySale::getAmount,
                JTimeGranularity.DAILY, DaySale::setGrowthRate,
                (current, previous) -> current - previous);
        assertNull(yoy.get(0).getGrowthRate());
        assertEquals(25.0, yoy.get(1).getGrowthRate(), 0.0001);

        List<DaySale> yoyDefault = new ArrayList<>();
        yoyDefault.add(new DaySale(LocalDate.of(2024, 1, 1), 125.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoyDefault, DaySale::getDay, DaySale::getAmount,
                JTimeGranularity.DAILY, DaySale::setGrowthRate,
                sale -> -4.0,
                (current, previous) -> current / previous);
        assertEquals(-4.0, yoyDefault.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testAutoDetectCustomFormula() {
        List<Sale> data = new ArrayList<>();
        data.add(new Sale(YearMonth.of(2024, 1), 100.0));
        data.add(new Sale(YearMonth.of(2024, 2), 150.0));
        JYoYCalculator.calculateChainRatio(
                data, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
                (current, previous) -> (current - previous) * 2);
        assertNull(data.get(0).getGrowthRate());
        assertEquals(100.0, data.get(1).getGrowthRate(), 0.0001);

        List<Sale> withDefault = new ArrayList<>();
        withDefault.add(new Sale(YearMonth.of(2024, 1), 100.0));
        withDefault.add(new Sale(YearMonth.of(2024, 2), 150.0));
        JYoYCalculator.calculateChainRatio(
                withDefault, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
                sale -> 9.0,
                (current, previous) -> (current - previous) * 2);
        assertEquals(9.0, withDefault.get(0).getGrowthRate(), 0.0001);
        assertEquals(100.0, withDefault.get(1).getGrowthRate(), 0.0001);

        List<Sale> yoy = new ArrayList<>();
        yoy.add(new Sale(YearMonth.of(2023, 6), 100.0));
        yoy.add(new Sale(YearMonth.of(2024, 6), 125.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoy, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
                (current, previous) -> current - previous);
        assertNull(yoy.get(0).getGrowthRate());
        assertEquals(25.0, yoy.get(1).getGrowthRate(), 0.0001);

        List<Sale> yoyDefault = new ArrayList<>();
        yoyDefault.add(new Sale(YearMonth.of(2024, 6), 125.0));
        JYoYCalculator.calculateYearOverYearRatio(
                yoyDefault, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
                sale -> -5.0,
                (current, previous) -> current - previous);
        assertEquals(-5.0, yoyDefault.get(0).getGrowthRate(), 0.0001);
    }

    @Test
    void testCustomFormulaSkipsMissingOrZeroPrevious() {
        AtomicInteger calls = new AtomicInteger();
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 0.0));
        data.add(new MonthlyData(2024, 2, 100.0));
        JYoYCalculator.calculateChainRatio(data, (current, previous) -> {
            calls.incrementAndGet();
            return current - previous;
        });
        assertEquals(0, calls.get(), "无对比期或上期为 0 时不应调用公式");
        assertNull(data.get(0).getGrowthRate());
        assertNull(data.get(1).getGrowthRate());

        AtomicInteger defaultCalls = new AtomicInteger();
        JYoYCalculator.calculateChainRatio(data, item -> 7.0, (current, previous) -> {
            defaultCalls.incrementAndGet();
            return current - previous;
        });
        assertEquals(0, defaultCalls.get(), "defaultFunction 分支不应调用公式");
        assertEquals(7.0, data.get(0).getGrowthRate(), 0.0001);
        assertEquals(7.0, data.get(1).getGrowthRate(), 0.0001);
    }

    @Test
    void testCustomFormulaFunctionFactories() {
        List<MonthlyData> data = new ArrayList<>();
        data.add(new MonthlyData(2024, 1, 100.0));
        data.add(new MonthlyData(2024, 2, 150.0));
        Function<List<MonthlyData>, List<MonthlyData>> formulaFn =
                JYoYCalculator.calculateChainRatioFn((current, previous) -> current - previous);
        assertEquals(50.0, formulaFn.apply(data).get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> withDefault = new ArrayList<>();
        withDefault.add(new MonthlyData(2024, 1, 100.0));
        withDefault.add(new MonthlyData(2024, 2, 150.0));
        Function<List<MonthlyData>, List<MonthlyData>> bothFn =
                JYoYCalculator.calculateChainRatioFn(item -> -2.0, (current, previous) -> current - previous);
        assertEquals(-2.0, bothFn.apply(withDefault).get(0).getGrowthRate(), 0.0001);
        assertEquals(50.0, withDefault.get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> yoy = new ArrayList<>();
        yoy.add(new MonthlyData(2023, 7, 100.0));
        yoy.add(new MonthlyData(2024, 7, 110.0));
        Function<List<MonthlyData>, List<MonthlyData>> yoyFn =
                JYoYCalculator.calculateYearOverYearRatioFn((current, previous) -> current - previous);
        assertEquals(10.0, yoyFn.apply(yoy).get(1).getGrowthRate(), 0.0001);

        List<MonthlyData> yoyDefault = new ArrayList<>();
        yoyDefault.add(new MonthlyData(2024, 7, 110.0));
        Function<List<MonthlyData>, List<MonthlyData>> yoyBothFn =
                JYoYCalculator.calculateYearOverYearRatioFn(item -> -3.0, (current, previous) -> current - previous);
        assertEquals(-3.0, yoyBothFn.apply(yoyDefault).get(0).getGrowthRate(), 0.0001);
    }

    /** 普通 POJO：月度销售，不实现 JGrowthRateData。 */
    static class Sale {
        private final YearMonth month;
        private final Double amount;
        private Double growthRate;

        Sale(YearMonth month, Double amount) {
            this.month = month;
            this.amount = amount;
        }

        YearMonth getMonth() {
            return month;
        }

        Double getAmount() {
            return amount;
        }

        Double getGrowthRate() {
            return growthRate;
        }

        void setGrowthRate(Double growthRate) {
            this.growthRate = growthRate;
        }
    }

    /** 普通 POJO：日销售，验证 DAILY 粒度。 */
    static class DaySale {
        private final LocalDate day;
        private final Double amount;
        private Double growthRate;

        DaySale(LocalDate day, Double amount) {
            this.day = day;
            this.amount = amount;
        }

        LocalDate getDay() {
            return day;
        }

        Double getAmount() {
            return amount;
        }

        Double getGrowthRate() {
            return growthRate;
        }

        void setGrowthRate(Double growthRate) {
            this.growthRate = growthRate;
        }
    }
}
