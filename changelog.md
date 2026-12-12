# Changelog

所有代码变更记录将在此文档中维护，遵循 [语义化版本 2.0.0](https://semver.org/) 规范。

## [1.3.1] - 2025-10-23

### 新增功能

- 新增 `yoy/JYoYCalculator` 同比环比工具类
- 实现 `crypto/CryptoService` 实现对称加密解密工具类的封装
- 实现 `i18n` 国际化语言
- 实现 `spi` 服务加载 

## [1.3.2] - 2026-1-2
### 新增功能
- 实现 `tree util` 排序

## [1.3.3] - 2026-3-21
### 新增功能
- 实现 `PlaceholderResolver` 字符串格式化
## [1.3.4] - 2026-3-22
### 新增功能
- 实现 `JResult` 实现结果基于java 类型的封装
## [1.3.4] - 2026-4-6
### 新增功能
- 实现 `ValueResolver` 添加值计算器 ${变量} 变量替换 #{#表达式}


## [1.5.0] - 2026-4-12
### 新增功能
- 实现 `MediaTypeManager` 实现媒体的定义

## [1.6.0] - 2026-4-16
### 新增功能
- 实现 `JQuickStatementResultMapper` 实现statement 和数据的映射

## [1.6.0] - 2026-4-26
### 新增功能
- 实现 `ValueTransformer` 实现value 和数据的映射
## [1.7.5] - 2026-5-1
### 新增功能
- 实现 `enable the console`

## [1.8.0] - 2026-5-8
### 新增功能
- 实现 beanutils
## [1.8.1] - 2026-5-16
### 新增功能
- 实现 格式化console 消息 

[2.2.0] - 2026-08-09

## 新增功能
- 新增 `to` / `tow` 方法，支持将数据转换为 JQuickRow 对象

## 优化改进
- 使用 ASM 字节码技术重构数据转换逻辑，替代原有反射实现
    - 转换 100 万条数据耗时从 18.656s 降低至 16.141s，性能提升约 **13.5%**
    - 单条数据转换耗时约 **16.1 微秒**，吞吐量达 **6.2 万条/秒**
    - 生成的字节码类采用缓存机制，避免重复加载

## 兼容性
- 完全兼容 v2.1.x 版本的 API 接口
- 依赖 JDK 1.8+，无需额外引入依赖

[2.5.0] - 2026-08-24

## 新增功能
- 改造 `JQuickBeanCopyUtils ` 方法

## 优化改进
- 使用 ASM 字节码技术重构数据转换逻辑，替代原有反射实现

## 兼容性
- 完全兼容 v2.1.x 版本的 API 接口
- 依赖 JDK 1.8+，无需额外引入依赖



[2.9.0] - 2026-08-24

## 新增功能
- 新增 `JCollectionUtils ` `JCollectorUtils ` `JComparatorUtils `方法
- 新增 `JLambdaKit ` `JStreamUtils `方法
- 优化 `yoy 同比环比 `方法
- 新增 `JGrowthRateFormula` 函数式接口，`JYoYCalculator` 支持自定义同比/环比增长率公式
- `JYoYCalculator` 在接口模式、字段引用模式、固定粒度、自动推断粒度及函数工厂中均支持 `formula`，可与 `defaultFunction` 组合使用
- 新增 `JValueConvertFunction<T>` 通用函数式转换接口，提供空值安全的 `convertOrDefault`
- `JQuickRow` 新增 `LocalDate`、`LocalTime`、`LocalDateTime`、`ZonedDateTime`、`Instant` 便捷读取方法，支持默认值、格式 pattern 和自定义转换函数
- `JQuickRow` 的 `getObject` / `getString` / `getInt` / `getLong` / `getDouble` / `getBoolean` / `getDate` 增加 `JValueConvertFunction<T>` 重载及默认值重载
- `JQuickRow.getAsConverted` 支持上述五种 `java.time` 目标类型
- 补充 `JYoYCalculator`、`JQuickRow`、通用转换接口相关单元测试

## 优化改进
- `JQuickRow` 类型转换统一复用安全转换逻辑：空列、转换返回 null 或运行时异常均回退到 null/默认值
- 清理 `JQuickRow` 中冗余类型转换和 `@SafeVarargs` 注解，严格 Java 8 编译无警告

## 兼容性
- 保持 JDK 1.8 兼容，不引入第三方依赖
