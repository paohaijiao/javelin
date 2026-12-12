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
package com.github.paohaijiao.i18n.sample.util;

/**
 * 测试夹具：位于 {@code com.github.paohaijiao.i18n.sample.util} 包，用于验证包级 bundle 查找。
 *
 * <p>对应的资源文件：</p>
 * <pre>
 * src/test/resources/com/github/paohaijiao/i18n/sample/util/messages_zh_CN.properties
 * src/test/resources/com/github/paohaijiao/i18n/sample/util/messages_en_US.properties
 * </pre>
 *
 * <p>父包 {@code com.github.paohaijiao.i18n.sample} 下也存在 messages bundle，
 * 用于验证“就近优先 + 逐级向上回溯”。</p>
 *
 * @author Martin
 * @version 1.0.0
 * @since 2026/08/24
 */
public class JQuickSampleUtil {

    /**
     * 静态内部类，用于验证 refClass 为内部类时取外部类所在包名。
     */
    public static class Inner {
    }
}
