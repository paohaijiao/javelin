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
package com.github.paohaijiao.i18n;

import com.github.paohaijiao.i18n.sample.other.JQuickSampleOther;
import com.github.paohaijiao.i18n.sample.util.JQuickSampleUtil;
import com.github.paohaijiao.i18n.spi.BundleLoaderSPI;
import com.github.paohaijiao.i18n.spi.DefaultBundleLoaderSPI;
import com.github.paohaijiao.i18n.spi.PackageLookupSPI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link Messages} 单元测试，覆盖 TC01 ~ TC13 验收清单。
 *
 * <p>测试用资源文件位于：</p>
 * <pre>
 * src/test/resources/com/github/paohaijiao/i18n/sample/util/messages_zh_CN.properties
 * src/test/resources/com/github/paohaijiao/i18n/sample/util/messages_en_US.properties
 * src/test/resources/com/github/paohaijiao/i18n/sample/messages_zh_CN.properties
 * src/test/resources/com/github/paohaijiao/i18n/sample/other/messages_zh_CN.properties
 * </pre>
 *
 * <p>全局兜底 bundle 复用项目原有的 {@code src/main/resources/i18n/messages_*.properties}。</p>
 *
 * @author Martin
 * @version 1.0.0
 * @since 2026/08/24
 */
@DisplayName("Messages 包级国际化")
class MessagesTest {

    /**
     * 当前包（sample.util）中文文案
     */
    private static final String CURRENT_PACKAGE_ZH = "当前包中文文案";

    /**
     * 父包（sample）中文文案
     */
    private static final String PARENT_PACKAGE_ZH = "父包文案";

    /**
     * 全局兜底中文文案
     */
    private static final String FALLBACK_ZH = "全局兜底中文文案";

    /**
     * key {@code both.parent.and.fallback} 在父包中的文案
     */
    private static final String BOTH_KEY_PARENT_TEXT = "父包文案（父包与全局兜底同时存在该key）";

    /**
     * key {@code both.parent.and.fallback} 在全局兜底 bundle 中的文案
     */
    private static final String BOTH_KEY_FALLBACK_TEXT = "全局兜底文案";

    @BeforeEach
    void setUp() {
        I18nConfig.reset();
        Messages.clearCache();
        I18nUtils.setLocale(Locale.SIMPLIFIED_CHINESE);
    }

    @AfterEach
    void tearDown() {
        I18nConfig.reset();
        Messages.clearCache();
        I18nUtils.clearThreadLocale();
    }

    @Test
    @DisplayName("TC01 当前包命中 key，返回当前包文案")
    void testTc01_currentPackageHit() {
        String text = Messages.getString(JQuickSampleUtil.class, "pkg.a.only");
        assertEquals(CURRENT_PACKAGE_ZH, text);
    }

    @Test
    @DisplayName("TC02 当前包无 key，向上回溯父包并命中")
    void testTc02_backtrackToParentPackage() {
        String text = Messages.getString(JQuickSampleUtil.class, "parent.only");
        assertEquals(PARENT_PACKAGE_ZH, text);
    }

    @Test
    @DisplayName("TC03 所有包均无 key，命中全局兜底 bundle")
    void testTc03_fallbackBundleHit() {
        String text = Messages.getString(JQuickSampleUtil.class, "fallback.only");
        assertEquals(FALLBACK_ZH, text);
    }

    @Test
    @DisplayName("TC04 所有包与兜底 bundle 都无 key，返回 key 原文且不抛异常")
    void testTc04_keyNotFoundReturnRawKey() {
        String key = "no.such.key.anywhere";
        String text = assertDoesNotThrow(() -> Messages.getString(JQuickSampleUtil.class, key));
        assertEquals(key, text);
    }

    @Test
    @DisplayName("TC05 占位符 {0} {1} 替换生效")
    void testTc05_messageFormatPlaceholder() {
        String text = Messages.getString(JQuickSampleUtil.class, "pkg.a.greeting", "张三", 3);
        assertEquals("你好，张三，你有3条新消息", text);
    }

    @Test
    @DisplayName("TC06 切换 zh_CN / en_US，同一 refClass + key 返回对应语种")
    void testTc06_localeSwitch() {
        assertEquals("中文语种文案", Messages.getString(JQuickSampleUtil.class, "pkg.a.locale.key"));

        I18nUtils.setLocale(Locale.US);
        assertEquals("English locale message", Messages.getString(JQuickSampleUtil.class, "pkg.a.locale.key"));
        assertEquals("Current package message", Messages.getString(JQuickSampleUtil.class, "pkg.a.only"));
    }

    @Test
    @DisplayName("TC07 关闭包回溯后不查父包，直接走全局兜底")
    void testTc07_disablePackageLookup() {
        // 开启回溯时命中父包
        assertEquals(BOTH_KEY_PARENT_TEXT, Messages.getString(JQuickSampleUtil.class, "both.parent.and.fallback"));

        I18nConfig.setEnablePackageLookup(false);
        Messages.clearCache();
        assertEquals(BOTH_KEY_FALLBACK_TEXT, Messages.getString(JQuickSampleUtil.class, "both.parent.and.fallback"));
    }

    @Test
    @DisplayName("TC08 相同 refClass + Locale 多次调用，bundle 只加载一次")
    void testTc08_bundleLoadedOnlyOnce() {
        CountingBundleLoaderSPI countingLoader = new CountingBundleLoaderSPI();
        I18nConfig.setBundleLoaderSPI(countingLoader);

        String first = Messages.getString(JQuickSampleUtil.class, "pkg.a.only");
        String second = Messages.getString(JQuickSampleUtil.class, "pkg.a.only");
        String third = Messages.getString(JQuickSampleUtil.class, "pkg.a.only");

        assertEquals(CURRENT_PACKAGE_ZH, first);
        assertEquals(first, second);
        assertEquals(first, third);
        assertEquals(1, countingLoader.getLoadCount(), "相同包与 Locale 的 bundle 只应加载一次");
    }

    @Test
    @DisplayName("TC09 包 A、包 B 同名 key，各自返回本包文案，互不覆盖")
    void testTc09_packageIsolation() {
        assertEquals("A包同名文案", Messages.getString(JQuickSampleUtil.class, "pkg.same.key"));
        assertEquals("B包同名文案", Messages.getString(JQuickSampleOther.class, "pkg.same.key"));
        assertEquals("B包独有文案", Messages.getString(JQuickSampleOther.class, "pkg.b.only"));
    }

    @Test
    @DisplayName("TC10 refClass 为内部静态类，取外部类包名并正常查找")
    void testTc10_nestedClassUsesEnclosingPackage() {
        String text = Messages.getString(JQuickSampleUtil.Inner.class, "pkg.a.only");
        assertEquals(CURRENT_PACKAGE_ZH, text);
    }

    @Test
    @DisplayName("TC11 自定义 PackageLookupSPI 改变遍历顺序后生效")
    void testTc11_customPackageLookupSpi() {
        // 默认策略：就近优先，命中当前包
        assertEquals("当前包顺序文案", Messages.getString(JQuickSampleUtil.class, "order.test.key"));

        // 自定义策略：父包优先，命中父包
        PackageLookupSPI parentFirstSPI = startPackage -> {
            List<String> packages = new ArrayList<>();
            String parent = JQuickPackageUtils.getParentPackage(startPackage);
            if (!parent.isEmpty()) {
                packages.add(parent);
            }
            packages.add(startPackage);
            return packages;
        };
        I18nConfig.setPackageLookupSPI(parentFirstSPI);
        Messages.clearCache();
        assertEquals("父包顺序文案", Messages.getString(JQuickSampleUtil.class, "order.test.key"));
    }

    @Test
    @DisplayName("TC12 refClass 为 String.class(java.lang)，逐级回溯后落到全局兜底")
    void testTc12_jdkClassFallsBackToGlobalBundle() {
        String text = assertDoesNotThrow(() -> Messages.getString(String.class, "fallback.only"));
        assertEquals(FALLBACK_ZH, text);
    }

    @Test
    @DisplayName("TC13 空 key、空白 key 边界测试")
    void testTc13_blankKeyBoundary() {
        assertNull(Messages.getString(JQuickSampleUtil.class, (String) null));
        assertEquals("", Messages.getString(JQuickSampleUtil.class, ""));
        assertEquals("   ", Messages.getString(JQuickSampleUtil.class, "   "));

        // 空白 key 应短路返回，不触发任何 bundle 加载
        CountingBundleLoaderSPI countingLoader = new CountingBundleLoaderSPI();
        I18nConfig.setBundleLoaderSPI(countingLoader);
        Messages.clearCache();
        Messages.getString(JQuickSampleUtil.class, "");
        Messages.getString(JQuickSampleUtil.class, "   ");
        assertEquals(0, countingLoader.getLoadCount(), "空白 key 不应触发资源包加载");
    }

    @Test
    @DisplayName("按 Package 重载方法正常工作")
    void testGetStringByPackage() {
        Package samplePackage = JQuickSampleUtil.class.getPackage();
        assertEquals(CURRENT_PACKAGE_ZH, Messages.getString(samplePackage, "pkg.a.only"));
        assertEquals("你好，李四，你有5条新消息",
                Messages.getString(samplePackage, "pkg.a.greeting", "李四", 5));
    }

    /**
     * 统计 bundle 加载次数的 {@link BundleLoaderSPI}，用于验证缓存命中。
     */
    private static final class CountingBundleLoaderSPI implements BundleLoaderSPI {

        private final DefaultBundleLoaderSPI delegate = new DefaultBundleLoaderSPI();

        private final AtomicInteger loadCount = new AtomicInteger();

        @Override
        public ResourceBundle load(String baseName, Locale locale, ClassLoader classLoader) {
            loadCount.incrementAndGet();
            return delegate.load(baseName, locale, classLoader);
        }

        /**
         * 获取加载次数。
         *
         * @return 实际调用底层加载的次数
         */
        int getLoadCount() {
            return loadCount.get();
        }
    }
}
