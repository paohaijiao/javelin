<p align="center">
  <img src="./images/jquick-logo.svg" width="680" alt="jquick-pdf logo" />
</p>

<h1 align="center">javelin</h1>

<p align="center">
  A lean, high-performance Java foundation framework — essential infrastructure components without the bloat.
</p>

<p align="center">
  <b>简体中文</b> | <a href="./readme-en.md">English</a>
</p>
<p align="center">
  🌐 <a href="https://www.jquick.org">JQuick Website</a> ·
  📖 <a href="https://github.com/paohaijiao">GitHub</a> ·
  📦 <a href="https://central.sonatype.com/artifact/io.github.paohaijiao/javelin">Maven Central</a>
</p>
<p align="center">
  🔗 <a href="https://github.com/paohaijiao/jquick-curl">jquick-curl</a> ·
  📂 <a href="https://github.com/paohaijiao/jquick-path">jquick-path</a> ·
  📊 <a href="https://github.com/paohaijiao/jquick-excel">jquick-excel</a> ·
  📄 <a href="https://github.com/paohaijiao/jquick-pdf">jquick-pdf</a> ·
  ☕ <a href="https://github.com/paohaijiao/jquick-java">jquick-java</a> ·
  🗄️ <a href="https://github.com/paohaijiao/jquick-sql">jquick-sql</a>
</p>
<p align="center">
 <a href="https://central.sonatype.com/artifact/io.github.paohaijiao/javelin"><img src="https://img.shields.io/maven-central/v/io.github.paohaijiao/javelin.svg?style=for-the-badge&label=Maven%20Central" alt="Maven Central" /></a>
 <a href="https://github.com/paohaijiao/javelin/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-blue.svg?style=for-the-badge" alt="License" /></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java 8+" />
</p>

---


## 目录

- [第一章：概述](#第一章概述)
    - [核心模块](#核心模块)
- [第二章：快速开始](#第二章快速开始)
    - [要求](#要求)
    - [Maven 依赖](#maven-依赖)
- [第三章：核心](#第三章核心)
    - [JEvaluator 函数参考](#jevaluator-函数参考)
        - [类型转换函数](#类型转换函数)
            - [toInteger](#1-tointeger-函数)
            - [toDouble](#2-todouble-函数)
            - [toFloat](#3-tofloat-函数)
            - [toString](#4-tostring-函数)
            - [parseToDate](#5-parsetodate-函数)
        - [数学函数](#数学函数)
            - [ceil](#1-ceil-函数)
            - [floor](#2-floor-函数)
            - [round](#3-round-函数)
            - [sum](#4-sum-函数)
            - [max](#5-max-函数)
            - [min](#6-min-函数)
            - [avg](#7-avg-函数)
        - [字符串函数](#字符串函数)
            - [toLower](#1-tolower-函数)
            - [toUpper](#2-toupper-函数)
            - [contains](#3-contains-函数)
            - [join](#4-join-函数)
            - [split](#5-split-函数)
            - [substring](#6-substring-函数)
            - [replace](#7-replace-函数)
            - [startsWith](#8-startswith-函数)
            - [endsWith](#9-endswith-函数)
        - [日期函数](#日期函数)
            - [dateFormat](#1-dateformat-函数)
        - [集合函数](#集合函数)
            - [length](#1-length-函数)
            - [trans](#2-trans-函数)
        - [✨ 自定义函数](#自定义函数)
    - [树函数参考](#树函数参考)
        - [构建树](#构建树)
        - [通过自定义方法访问树](#通过自定义方法访问树)
- [第四章：资源](#第四章资源)
    - [文件加载](#加载文件到字符串)
    - [配置文件加载](#加载-spring-配置文件)
- [第五章：提供者](#第五章提供者)
- [第六章：扫描](#第六章扫描)
- [第七章：事件](#第七章事件)
    - [事件服务](#1-定义一个-eventservice)
    - [事件定义](#2-定义一个-event)
    - [事件发布](#3-发布一个事件)
- [第八章：国际化（i18n）](#第八章国际化i18n)
    - [资源文件约定](#1-资源文件约定)
    - [调用方式](#2-调用方式)
    - [查找顺序](#3-查找顺序)
    - [切换语言](#4-切换语言)
    - [全局配置](#5-全局配置)
    - [SPI 扩展点](#6-spi-扩展点)
    - [注意事项](#7-注意事项)
- [第九章：函数式工具](#第九章函数式工具)
    - [JNumberUtils 数值运算](#91-jnumberutils--数值运算)
    - [JMapperUtil 列表映射](#92-jmapperutil--列表映射)
    - [JLambdaFunction 函数组合](#93-jlambdafunction--函数组合)
    - [JCollectorUtils 统计收集器](#94-jcollectorutils--统计收集器)
    - [JComparatorUtils 比较器构建](#95-jcomparatorutils--比较器构建)
    - [JCollectionUtils 集合操作](#96-jcollectionutils--集合操作)
    - [JStreamUtils Stream 管道](#97-jstreamutils--stream-管道)
        - [方法引用字段计算](#方法引用字段计算)
    - [JLambdaKit 行为抽象](#98-jlambdakit--行为抽象)
    - [JLambda 安全函数与多参数](#99-jlambda-安全函数与多参数)
    - [同比环比计算 JYoYCalculator](#910-同比环比计算-jyoycalculator)
    - [JQuickRow 时间类型与通用转换](#911-jquickrow-时间类型与通用转换)

## 第一章：概述

```string
javelin 是一个精简、高性能的 Java 框架，旨在以最小的开销加速后端开发。
以其速度和精确性命名，javelin 提供了必要的基础设施组件，而无需臃肿的全栈解决方案。
```

---

| Module       | Description                     |
|--------------|---------------------------------|
| **Core**     | Lightweight DI container        |
| **Resource** | Enhanced resource management    |
| **Provider** | Type-safe configuration binding |
| **Scan**     | Automatic component detection   |
| **Event**    | Pub/sub event system            |
| **MyBatis**  | Simplified MyBatis integration  |

## 第二章：快速开始

### 环境要求

- Java 8
- Maven/Gradle

```xml
<!-- Maven -->
<dependency>
    <groupId>io.github.paohaijiao</groupId>
    <artifactId>javelin</artifactId>
    <version>${version}</version>
</dependency>
```

## 第三章：核心功能

### JEvaluator函数参考

#### 基础用法

```java
List<Object> args = new ArrayList<>();
args.add(argument1);
args.add(argument2);
Object result = JEvaluator.evaluateFunction(JMethodEnums.[functionName].getMethod(), args);
```

## 📊 类型转换函数

| Function      | Syntax                    | Parameters   | Return Type | Description               |
|---------------|---------------------------|--------------|-------------|---------------------------|
| `toInteger`   | `toInteger(value)`        | 1 (any type) | Integer     | Converts value to Integer |
| `toDouble`    | `toDouble(value)`         | 1 (any type) | Double      | Converts value to Double  |
| `toFloat`     | `toFloat(value)`          | 1 (any type) | Float       | Converts value to Float   |
| `toString`    | `toString(value)`         | 1 (any type) | String      | Converts value to String  |
| `parseToDate` | `parseToDate(str,format)` | 2 (String)   | Date        | Parses string to Date     |

1. toInteger function

```java      
  List<Object> args = new ArrayList<>();
        args.add("1");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.toInteger.getMethod(), args);
        System.out.println(result); 
```

2. toDouble function

```java   
  List<Object> args = new ArrayList<>();
        args.add(1.5);
        Object result1 = JEvaluator.evaluateFunction(JMethodEnums.toDouble.getMethod(), args);
```

3. toFloat

```java   
  List<Object> args = new ArrayList<>();
        args.add(1.5);
        Object result1 = JEvaluator.evaluateFunction(JMethodEnums.toFloat.getMethod(), args);
```

4. toString

```java
     List<Object> args = new ArrayList<>();
        args.add(1.5);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.toString.getMethod(), args);
```

5. parseToDate

```java   
        List<Object> args = new ArrayList<>();
        args.add("2019-04-25 16:23:23");
        args.add("yyyy-MM-dd HH:mm:ss");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.parseToDate.getMethod(), args);
        System.out.println(result);
```

## 🔢 数学函数

| Function | Syntax              | Parameters          | Return Type | Description                    |
|----------|---------------------|---------------------|-------------|--------------------------------|
| `ceil`   | `ceil(number)`      | 1 (Number)          | Double      | Rounds up to nearest integer   |
| `floor`  | `floor(number)`     | 1 (Number)          | Double      | Rounds down to nearest integer |
| `round`  | `round(num,digits)` | 2 (Number, Integer) | Double      | Rounds to specified decimals   |
| `sum`    | `sum(values...)`    | ≥1 (Numbers)        | Number      | Sums all arguments             |
| `max`    | `max(values...)`    | ≥1 (Numbers)        | Number      | Returns maximum value          |
| `min`    | `min(values...)`    | ≥1 (Numbers)        | Number      | Returns minimum value          |
| `avg`    | `avg(values...)`    | ≥1 (Numbers)        | Double      | Calculates average             |

1. ceil function

```java   
List<Object> args = new ArrayList<>();
args.add(1.5);
Object ceil= JEvaluator.evaluateFunction(JMethodEnums.ceil.getMethod(), args); 
```

2. floor function

```java   
        List<Object> args = new ArrayList<>();
        args.add(1.5);
        Object floor= JEvaluator.evaluateFunction(JMethodEnums.floor.getMethod(), args); 
```

3. round function

```java   
        List<Object> args1 = new ArrayList<>();
        args1.add(1.5321321312);
        args1.add(2);
        Object round= JEvaluator.evaluateFunction(JMethodEnums.round.getMethod(), args1);
        System.out.println(result);
```

4. sum function

```java
        List<Object> args = new ArrayList<>();
        args.add(10);
        args.add(11);
        args.add(12);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.sum.getMethod(), args);
        System.out.println(result);
```

5. max function

```java
        List<Object> args = new ArrayList<>();
        args.add(1);
        args.add(2);
        args.add(3);
        args.add(4);
        args.add(5);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.max.getMethod(), args);
        System.out.println(result); 
```

6. min function

```java
        List<Object> args = new ArrayList<>();
        args.add(1);
        args.add(2);
        args.add(3);
        args.add(4);
        args.add(5);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.min.getMethod(), args);
        System.out.println(result); 
```

7. avg function

```java
        List<Object> args = new ArrayList<>();
        args.add(1);
        args.add(2);
        args.add(3);
        args.add(4);
        args.add(5);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.avg.getMethod(), args);
        System.out.println(result); 
```

## 🔤 字符串函数

| Function     | Syntax                     | Parameters           | Return Type | Description                  |
|--------------|----------------------------|----------------------|-------------|------------------------------|
| `toLower`    | `toLower(str)`             | 1 (String)           | String      | Converts to lowercase        |
| `toUpper`    | `toUpper(str)`             | 1 (String)           | String      | Converts to uppercase        |
| `contains`   | `contains(str,substr)`     | 2 (String)           | Boolean     | Checks if contains substring |
| `join`       | `join(delimiter,items...)` | ≥2 (String, Objects) | String      | Joins with delimiter         |
| `split`      | `split(str,delimiter)`     | 2 (String)           | String[]    | Splits string by delimiter   |
| `substring`  | `substring(str,start,end)` | 3 (String, int, int) | String      | Extracts substring           |
| `replace`    | `replace(str,target,rep)`  | 3 (String)           | String      | Replaces all occurrences     |
| `startsWith` | `startsWith(str,prefix)`   | 2 (String)           | Boolean     | Checks string prefix         |
| `endsWith`   | `endsWith(str,suffix)`     | 2 (String)           | Boolean     | Checks string suffix         |

1. toLower function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.toLower.getMethod(), args);
        System.out.println(result); 
```

2. toUpper function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.toUpper.getMethod(), args);
        System.out.println(result); 
```

3. contains function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        args.add("Hello");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.contains.getMethod(), args);
        System.out.println(result);
 ```

4. join function

```java
        List<Object> args = new ArrayList<>();
        List<String> items = new ArrayList<>();
        items.add("12344");
        items.add("12345");
        args.add(items);
        args.add(",");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.join.getMethod(), args);
        System.out.println(result);
```

5. split function

```java
   List<Object> args = new ArrayList<>();
   args.add("123,12344");
   args.add(",");
   Object result = JEvaluator.evaluateFunction(JMethodEnums.split.getMethod(), args);
   System.out.println(result); 
```

6. substring function

```java
        List<Object> args = new ArrayList<>();
        args.add("substring");
        args.add(1);
        args.add(3);
        Object result = JEvaluator.evaluateFunction(JMethodEnums.substring.getMethod(), args);
        System.out.println(result);
```

7. replace function

```java
        List<Object> args = new ArrayList<>();
        args.add("replace");
        args.add("ep");
        args.add("2345");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.replace.getMethod(), args);
        System.out.println(result); 
```

8. startsWith function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        args.add("Hel1lo");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.startsWith.getMethod(), args);
        System.out.println(result);
```

9. endsWith function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        args.add("World");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.endsWith.getMethod(), args);
        System.out.println(result);
```

## 📅 日期函数

| Function     | Syntax                    | Parameters       | Return Type | Description            |
|--------------|---------------------------|------------------|-------------|------------------------|
| `dateFormat` | `dateFormat(date,format)` | 2 (Date, String) | String      | Formats date to string |

1. dateFormat function

```java
        List<Object> args = new ArrayList<>();
        args.add(new Date());
        args.add("yyyy-MM-dd HH:mm:ss");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.dateFormat.getMethod(), args);
        System.out.println(result);
```

## ✨ 集合函数

| Function | Syntax            | Parameters  | Return Type | Description               |
|----------|-------------------|-------------|-------------|---------------------------|
| `length` | `length(array)`   | 1 (Array)   | Integer     | Returns array/list length |
| `trans`  | `trans(src,dest)` | 2 (Objects) | Object      | Transforms between types  |

1. length function

```java
        List<Object> args = new ArrayList<>();
        args.add("Hello World");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.length.getMethod(), args);
        System.out.println(result);
```

2. trans function

```java
        JContext contextParams = new JContext();
        contextParams.put("1","男");
        contextParams.put("2","女");
        List<Object> args = new ArrayList<>();
        args.add(contextParams);
        args.add("1");
        Object result = JEvaluator.evaluateFunction(JMethodEnums.trans.getMethod(), args);
        System.out.println(result);
```

## 📦 自定义函数(插件函数)

```java
        JEvaluator.registerFunction("daysBetween", (BiFunction<Object, Object, Object>) (date1, date2) -> {
            long diff = ((Date) date2).getTime() - ((Date) date1).getTime();
            return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
        });
        Date today = new Date();
        Date nextWeek = new Date(today.getTime() + 7 * 24 * 60 * 60 * 1000);
        Object result = JEvaluator.evaluateFunction("daysBetween", Arrays.asList(today,nextWeek));
        System.out.println(result);
```

## 树型数据构建

1. build tree

```java
     List<JDept> deptList = new ArrayList<>();
        deptList.add(new JDept(1L, 0L, "总公司"));
        deptList.add(new JDept(2L, 1L, "技术部"));
        deptList.add(new JDept(3L, 1L, "市场部"));
        deptList.add(new JDept(4L, 2L, "后端组"));
        deptList.add(new JDept(5L, 2L, "前端组"));
        List<JDept> tree = JTreeUtil.build(deptList, 0L);
        List<JDept> flattenList = JTreeUtil.flatten(tree, JDept::getChildren);
        JDept node = JTreeUtil.findNode(tree, 2L, JDept::getId, JDept::getChildren);
        System.out.println(node);
```

2. 通过内置函数获取树节点

```java
    List<JDept> deptList = new ArrayList<>();
        deptList.add(new JDept(1L, 0L, "总公司"));
        deptList.add(new JDept(2L, 1L, "技术部"));
        deptList.add(new JDept(3L, 1L, "市场部"));
        deptList.add(new JDept(4L, 2L, "后端组"));
        deptList.add(new JDept(5L, 2L, "前端组"));
        deptList.add(new JDept(6L, 4L, "程序员小李"));
        deptList.add(new JDept(7L, 4L, "程序员小网"));
        deptList.add(new JDept(8L, 5L, "售后1"));
        deptList.add(new JDept(9L, 5L, "售后2"));
        deptList.add(new JDept(10L, 6L, "程序员小李的孩子1"));
        deptList.add(new JDept(11L, 6L, "程序员小李的孩子2"));
        List<JDept> tree = JTreeUtil.build(deptList, 0L);
        Map<Long, JDept> nodeMap = deptList.stream().collect(Collectors.toMap(JDept::getId, dept -> dept));
        // 获取所有子节点
        JDept techDept = JTreeUtil.findNode(tree, 4L, JDept::getId, JDept::getChildren);
        List<JDept> allChildren = JTreeUtil.getAllChildren(techDept, JDept::getChildren);
        System.out.println("技术部所有子部门: " + allChildren.stream().map(JDept::getName).collect(Collectors.toList()));
        // 获取直接子节点
        List<JDept> directChildren = JTreeUtil.getDirectChildren(techDept, JDept::getChildren);
        System.out.println("技术部直接子部门: " + directChildren.stream().map(JDept::getName).collect(Collectors.toList()));
        // 获取所有父节点（从近到远）
        JDept backendGroup = JTreeUtil.findNode(tree, 4L, JDept::getId, JDept::getChildren);
        List<JDept> parents = JTreeUtil.getParents(backendGroup, null, JDept::getId, JDept::getParentId, nodeMap, false);
        System.out.println("后端组的上级部门: " + parents.stream().map(JDept::getName).collect(Collectors.toList()));
        // 获取兄弟节点
        List<JDept> siblings = JTreeUtil.getSiblings(backendGroup, null, JDept::getId, JDept::getParentId, JDept::getChildren, nodeMap, false);
        System.out.println("后端组的兄弟部门: " + siblings.stream().map(JDept::getName).collect(Collectors.toList()));
```

## 第四章：资源加载

1. 文件加载

```java
        JReader fileReader = new JFileReader("data/rule.txt");
        JAdaptor context = new JAdaptor(fileReader);
        System.out.println(context.getRuleContent());
```

2. 配置文件加载

```java
@Test
public void test() throws IOException {
JEnvironmentAware configLoader = new JEnvironmentAware();
System.out.println("Dev Environment:");
printConfigs(configLoader);
configLoader.setActiveProfile("prod");
System.out.println("\nProd Environment:");
printConfigs(configLoader);
}
private static void printConfigs(JEnvironmentAware configLoader) {
System.out.println("App Name: " + configLoader.getProperty("app.name"));
System.out.println("DB URL: " + configLoader.getProperty("database.url"));
System.out.println("DB Username: " + configLoader.getProperty("database.username"));
System.out.println("DB Pool Size: " + configLoader.getProperty("database.pool-size"));
}
```

## 第四章：bean 的加载

```java
Properties config = new Properties();
config.setProperty("bean.container.mode", "simple"); // 或 "simple"
JBeanProvider container = JBeanProviderFactory.createProvider(config);
JBeanDefinitionModel serviceDef = new JBeanDefinitionModel(ProviderUserServiceImpl.class);
container.registerBeanDefinition("myService", serviceDef);
if (container instanceof JProxyEnhancedBeanProvider) {
container.registerInterceptor("myService", invocation -> {
System.out.println("拦截方法: " + invocation.getMethod().getName());
long start = System.currentTimeMillis();
try {
return invocation.proceed();
} finally {
System.out.println("方法执行耗时: " + (System.currentTimeMillis() - start) + "ms");
}
});
}
ProviderUserService service = container.getBean("myService", ProviderUserService.class);
ProviderUserService service1 = container.getBean(ProviderUserService.class);
service.sayHello("haha");
service1.sayHello("haha1");
```

## 第六章 : bean 扫描

```java
        JAnnotationConfigApplicationContext context =
                new JAnnotationConfigApplicationContext("com.github.paohaijiao");
        JUserRule userService = context.getBean("jUserRule", JUserRule.class);
        System.out.println(userService.findUser(1L));
```

## 第七章：事件系统

#### 1.定义事件服务

```java
@JComponent
public class ParentEventService {
private boolean parentEventReceived = false;
private String lastParentMessage;

    @JEventListener
    public void handleParentEvent(JunitTest.ParentTestEvent event) {
        this.parentEventReceived = true;
        this.lastParentMessage = event.getMessage();
    }

    public boolean isParentEventReceived() {
        return parentEventReceived;
    }

    public String getLastParentMessage() {
        return lastParentMessage;
    }
}
```

#### 2. 定义一个事件

```java
    public static class AnotherTestEvent extends JApplicationEvent {
        public AnotherTestEvent(Object source, String message) {
            super(source);
        }
    }


    public static class ParentTestEvent extends JApplicationEvent {
        private final String message;

        public ParentTestEvent(Object source, String message) {
            super(source);
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class ChildTestEvent extends ParentTestEvent {
        public ChildTestEvent(Object source, String message) {
            super(source, message);
        }
    }
```

#### 3. 发布事件

```java
 JEventSupportedApplicationContext context = new JEventSupportedApplicationContext("com.github.paohaijiao.test");
 System.out.println("Registered beans: " );
 ParentEventService service = context.getBean("parentEventService", ParentEventService.class);
 context.publishEvent(new AnotherTestEvent(context, "Child Message"));
```



## 第八章：国际化（i18n）

javelin 的 i18n 采用与 `Messages` 一致的 **包级资源包 + 逐级回溯** 模型：

- 资源文件按 Java 包存放，**同一包下所有类共享同一个 bundle**；
- `key` 是人工手写的业务语义字符串，**不会根据类名、字段名自动拼接生成**；
- 查找时从 `refClass` 所在包开始，**就近优先**，命中即返回；未命中则逐级向上回溯父包，最后落到全局兜底 bundle；
- 任何层级都找不到时返回 `key` 原文并打印 DEBUG 日志，**不抛异常**。

### 1. 资源文件约定

在 `src/main/resources` 下按包路径建目录，放 `messages_{locale}.properties`：

```text
src/main/resources/
└── com/github/paohaijiao/util/
    ├── messages_zh_CN.properties
    └── messages_en_US.properties
```

`com/github/paohaijiao/util/messages_zh_CN.properties`：

```properties
# 同包共享，key 人工维护
welcome=欢迎使用 javelin
greeting=你好，{0}！当前共有 {1} 个任务
```

`com/github/paohaijiao/util/messages_en_US.properties`：

```properties
welcome=Welcome to javelin
greeting=Hello {0}! You have {1} tasks
```

> 文件必须用 **UTF-8** 保存，中文可直接书写，不需要 `\uXXXX` 转义。

### 2. 调用方式

```java
// 1. 取本包文案：refClass 只用于提取所在包
String text = Messages.getString(JQuickStringUtils.class, "welcome");

// 2. 带占位符（JDK MessageFormat 语法 {0} {1}）
String greeting = Messages.getString(JQuickStringUtils.class, "greeting", "张三", 3);
// 结果：你好，张三！当前共有 3 个任务

// 3. 只有包信息时使用 Package 重载
Package pkg = JQuickStringUtils.class.getPackage();
String fromPackage = Messages.getString(pkg, "greeting", "李四", 5);

// 4. 未命中返回 key 原文，不抛异常
String raw = Messages.getString(JQuickStringUtils.class, "not.exists.key");
// 结果：not.exists.key

// 5. 清空资源包缓存（语言包热更新或测试隔离）
Messages.clearCache();
```

| 方法 | 说明 |
|------|------|
| `Messages.getString(Class<?> refClass, String key)` | 按 refClass 所在包获取文案 |
| `Messages.getString(Class<?> refClass, String key, Object... args)` | 同上，并替换 `{0}`、`{1}` 占位符 |
| `Messages.getString(Package pkg, String key, Object... args)` | 按包名获取文案 |
| `Messages.clearCache()` | 清空资源包缓存 |

### 3. 查找顺序

假设 `JQuickStringUtils` 位于 `com.github.paohaijiao.util`，Locale 为 `zh_CN`：

```text
com.github.paohaijiao.util.messages_zh_CN   ① 就近优先，命中即返回，不再向上查找
com.github.paohaijiao.messages_zh_CN        ② 未命中，回溯父包
com.github.messages_zh_CN                   ③
com.messages_zh_CN                          ④ 逐级上溯直到顶级包
i18n/messages_zh                            ⑤ 全局兜底 bundle
─────────────────────────────────────────────
全部未命中 → 返回 key 原文 + DEBUG 日志，不抛异常
```

### 4. 切换语言

`Messages` 复用原有 `I18nUtils` 的 Locale 设置，两者共享同一套语言环境，原有代码无需改动：

```java
I18nUtils.setLocale(Locale.SIMPLIFIED_CHINESE);
System.out.println(Messages.getString(JQuickStringUtils.class, "welcome"));  // 欢迎使用 javelin

I18nUtils.setLocale(Locale.US);
System.out.println(Messages.getString(JQuickStringUtils.class, "welcome"));  // Welcome to javelin

// 线程级 Locale 清理
I18nUtils.clearThreadLocale();
```

> 资源包缓存键为 `(包名, Locale)`，切换语言只是换缓存键，天然隔离，无需手动刷新。

### 5. 全局配置

```java
// 关闭逐级回溯：只查 refClass 所在包，随后直接走全局兜底。默认 true
I18nConfig.setEnablePackageLookup(false);

// 更换全局兜底 bundle 名称，默认 i18n/messages
I18nConfig.setFallbackBundleName("i18n/global-messages");

// 恢复全部默认配置
I18nConfig.reset();
```

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `enablePackageLookup` | `true` | 是否开启逐级向上回溯父包查找 |
| `fallbackBundleName` | `i18n/messages` | 全局兜底 bundle 名称 |

### 6. SPI 扩展点

#### ① PackageLookupSPI —— 自定义包回溯遍历策略

```java
// 父包优先：适合“父包统一覆盖子包文案”的场景
PackageLookupSPI parentFirst = startPackage -> {
    List<String> packages = new ArrayList<>();
    String parent = JQuickPackageUtils.getParentPackage(startPackage);
    if (!parent.isEmpty()) {
        packages.add(parent);
    }
    packages.add(startPackage);
    return packages;
};
I18nConfig.setPackageLookupSPI(parentFirst);
```

#### ② BundleLoaderSPI —— 自定义资源加载

把文案来源换成数据库、配置中心或远程服务：

```java
public class DatabaseBundleLoaderSPI implements BundleLoaderSPI {
    @Override
    public ResourceBundle load(String baseName, Locale locale, ClassLoader classLoader) {
        Map<String, String> rows = messageDao.select(baseName, locale.toString());
        return rows.isEmpty() ? null : new MapResourceBundle(rows);
    }
}

I18nConfig.setBundleLoaderSPI(new DatabaseBundleLoaderSPI());
```

> 约定：找不到资源时返回 `null`，不要抛 `MissingResourceException`，由 `Messages` 统一决定是否继续回溯或走兜底。

#### ③ 注册方式

1. **显式注册**（优先级最高）：`I18nConfig.setPackageLookupSPI(...)` / `I18nConfig.setBundleLoaderSPI(...)`；
2. **SPI 自动发现**：在 `src/main/resources/META-INF/services/` 下新建文件，文件名为接口全限定名，内容为实现类全限定名：

```text
src/main/resources/META-INF/services/com.github.paohaijiao.i18n.spi.BundleLoaderSPI
```

```text
com.example.mybatis.DatabaseBundleLoaderSPI
```

### 7. 注意事项

- **就近优先可能不符合“统一覆盖子包”的预期**：父子包存在同名 key 时子包胜出；需要反过来就注册父包优先的 `PackageLookupSPI`。
- **包内放 `messages.properties`（无 locale 后缀）会在所有语种下作为最后候选命中**，这是 JDK 标准语义，容易被忽略。
- **未命中的包不会进缓存**：只有成功加载的 bundle 才缓存，未命中 key 的包每次都会重新探测，包层级深且有高频未命中时有额外开销。
- **缓存使用 `SoftReference`**：内存紧张时会被 GC 回收并重新加载，这是防止类加载器泄漏的设计代价。
- **`Locale` 与 `I18nUtils` 共享**：这是为向后兼容刻意设计的，无法独立于 `I18nUtils` 设置语言。
- **向后兼容**：原有 `I18nUtils` 的 `getMessage` / `containsKey` / `getKeys` / `clearCache` 等 API 全部保留，`Messages` 是新增入口，存量调用无需修改。

## 第九章：函数式工具

`com.github.paohaijiao.lamda` 包下新增 8 个工具类，全部基于纯 JDK 8 实现，无第三方依赖，只暴露静态方法。统一约定：空集合/ null 输入返回空集合或空 Map，不返回 null；必填参数用 `Objects.requireNonNull` 校验。

### 9.1 JNumberUtils —— 数值运算

标量变参运算与集合聚合均提供 `int` / `long` / `double` 版本。求差、求商以第一个非 null 元素为被减数/被除数；空集合求和、求差返回 0，求积、求商返回 1；除数为 0 抛 `ArithmeticException`。

```java
// 标量变参运算
int s = JNumberUtils.sum(1, 2, 3);            // 6
int d = JNumberUtils.subtract(10, 2, 3);      // 5
int p = JNumberUtils.product(2, 3, 4);        // 24
double q = JNumberUtils.divide(24, 2, 3);     // 4.0
int c = JNumberUtils.clamp(9, 0, 5);          // 5
double r = JNumberUtils.round(1.235, 2);      // 1.24 (HALF_UP)

// 集合聚合：以取值函数抽取字段
List<Order> orders = Arrays.asList(
        new Order("north", 120), new Order("south", 80));
int total = JNumberUtils.sum(orders, Order::getAmount);              // 200
long totalLong = JNumberUtils.sumAsLong(orders, o -> o.getAmount()); // 200L
double avg = JNumberUtils.avgAsDouble(orders, Order::getAmount);     // 100.0
int diff = JNumberUtils.subtract(orders, Order::getAmount);          // 40 (120 - 80)
int gap = JNumberUtils.range(orders, Order::getAmount);              // 40
double median = JNumberUtils.median(orders, o -> (double) o.getAmount());
double stdDev = JNumberUtils.stdDev(orders, o -> (double) o.getAmount());

// 分组统计、TopN / BottomN
Map<String, Integer> byRegion = JNumberUtils.groupSum(orders, Order::getRegion, Order::getAmount);
Map<String, Integer> productByRegion = JNumberUtils.groupProduct(orders, Order::getRegion, Order::getAmount);
List<Integer> top2 = JNumberUtils.topN(orders, Order::getAmount, 2);    // [120, 80]
List<Integer> bottom1 = JNumberUtils.bottomN(orders, Order::getAmount, 1);

// 字段方法引用：getter 返回 Integer/Double/BigDecimal 等 Number 时用 Field 系列
double sum2 = JNumberUtils.sumField(orders, Order::getAmount);        // 200.0
double avg2 = JNumberUtils.avgField(orders, Order::getAmount);        // 100.0
Order maxOrder = JNumberUtils.maxField(orders, Order::getAmount);     // 金额最大的 Order
Order minOrder = JNumberUtils.minField(orders, Order::getAmount);
// computeField：apply 提取 + BinaryOperator 归约，支持 BigDecimal 精确累加
Integer total2 = JNumberUtils.computeField(orders, Order::getAmount, 0, Integer::sum);
```

> `sum` / `sumAsLong` 等用 `ToIntFunction`/`ToLongFunction`，getter 需返回基本类型或对应包装类型；`sumField` / `avgField` / `maxField` / `minField` / `computeField` 用 `Function<T, ? extends Number>`，返回任意 `Number` 的 `Order::getAmount` 都能直接传。字段值为 null 按 0 处理。

### 9.2 JMapperUtil —— 列表映射

对 `List` 做声明式转换，语义与 `Stream.map` 一致。null/空列表返回空集合，mapper 为 null 抛 `NPE`。

```java
List<String> words = Arrays.asList("a", "bb", "ccc");

JMapperUtil.map(words, String::length);                       // [1, 2, 3]
JMapperUtil.mapList(words, String::length);                   // map 的别名
JMapperUtil.map(words, w -> w.length() > 1, String::toUpperCase); // 先过滤再映射: [BB, CCC]
JMapperUtil.mapNotNull(words, w -> w.length() > 2 ? w : null); // [ccc]，丢弃 mapper 返回的 null
JMapperUtil.mapToSet(words, String::length);                  // [1, 2, 3]
JMapperUtil.mapToMap(words, String::length, Function.identity(),
                (first, second) -> first + second);            // 重复 key 时合并
JMapperUtil.groupBy(words, String::length);                    // {1=[a], 2=[bb], 3=[ccc]}
JMapperUtil.flatMap(words, w -> Arrays.asList(w.split("")));
JMapperUtil.join(words, Function.identity(), ",");            // "a,bb,ccc"

// null 元素会原样交给 mapper，需自行处理
JMapperUtil.map(Arrays.asList("a", null), w -> w == null ? 0 : w.length()); // [1, 0]

JMapperUtil.mapIfPresent(Optional.of("42"), Integer::parseInt); // Optional[42]
JMapperUtil.mapOrElse(Optional.<String>empty(), Integer::parseInt, 0); // 0
```

> 注意：`map` 会把 null 元素交给 mapper，与 `Stream.map` 一致；如果 mapper 不接受 null，请先用带 `Predicate` 的重载过滤。

### 9.3 JLambdaFunction —— 函数组合

包装 `Function` / `Predicate`，提供异常兜底、分支、组合与记忆化。

```java
Function<String, Integer> parse = JLambdaFunction.safe(Integer::parseInt, -1);
parse.apply("abc");                                   // -1，返回 null 或抛异常时回退

Function<String, Optional<Integer>> opt = JLambdaFunction.optional(Integer::parseInt);
Function<Integer, String> branch = JLambdaFunction.ifElse(n -> n > 0,
        n -> "positive: " + n, n -> "non-positive: " + n);
Predicate<Integer> positive = JLambdaFunction.not(n -> n <= 0);

List<Function<?, ?>> funcs = Arrays.asList(
        (Function<Integer, Integer>) n -> n + 1,
        (Function<Integer, Integer>) n -> n * 2);
JLambdaFunction.<Integer, Integer>andThen(funcs).apply(3); // ((3+1)*2) = 8
JLambdaFunction.<Integer, Integer>compose(funcs).apply(3); // ((3*2)+1) = 7，逆序组合

AtomicInteger calls = new AtomicInteger();
Function<Integer, Integer> cached = JLambdaFunction.memoize(n -> {
    calls.incrementAndGet();
    return n * n;
});
cached.apply(4); cached.apply(4); calls.get();         // 1，相同入参只计算一次
```

### 9.4 JCollectorUtils —— 统计收集器

提供统计型 `Collector` 工厂，以及直接对集合聚合的空安全便捷方法。结果 Map 用 `LinkedHashMap` 保序。

```java
// Collector 工厂，配合 Stream.collect
Map<String, Long> count = orders.stream().collect(JCollectorUtils.countingBy(Order::getRegion));
Map<String, Integer> sum = orders.stream().collect(
        JCollectorUtils.summingIntBy(Order::getRegion, Order::getAmount));
Map<String, Double> avg = orders.stream().collect(
        JCollectorUtils.averagingBy(Order::getRegion, o -> (double) o.getAmount()));
Map<String, IntSummaryStatistics> stats = orders.stream().collect(
        JCollectorUtils.summarizingIntBy(Order::getRegion, Order::getAmount));
Map<String, Map<String, Long>> twoLevel = orders.stream().collect(
        JCollectorUtils.groupingByTwo(Order::getRegion, Order::getCategory, Collectors.counting()));
List<Order> distinct = orders.stream().collect(JCollectorUtils.distinctBy(Order::getOrderNo));
String names = orders.stream().collect(JCollectorUtils.joiningBy(Order::getOrderNo, ","));

// 便捷方法：直接传 Collection
Map<String, Integer> sum2 = JCollectorUtils.sumIntBy(orders, Order::getRegion, Order::getAmount);
Map<String, Double> avg2 = JCollectorUtils.avgBy(orders, Order::getRegion, o -> (double) o.getAmount());
Map<String, Order> maxPerRegion = JCollectorUtils.maxValueBy(orders, Order::getRegion,
        Comparator.comparingInt(Order::getAmount));
List<Order> unique = JCollectorUtils.distinct(orders, Order::getOrderNo);
```

### 9.5 JComparatorUtils —— 比较器构建

按字段构建比较器、多字段串联、null 安全与升降序切换，返回类型均为明确的 `Comparator<T>`，无 unchecked 强转。

```java
Comparator<Order> byAmount = JComparatorUtils.by(Order::getAmount);          // Comparable 字段升序
Comparator<Order> byAmountDesc = JComparatorUtils.byDesc(Order::getAmount);
Comparator<Order> byInt = JComparatorUtils.byInt(Order::getAmount);          // 原始类型字段
Comparator<Order> multi = JComparatorUtils.chain(
        JComparatorUtils.by(Order::getRegion),
        JComparatorUtils.byDesc(Order::getAmount));                          // 先按地区，再按金额降序
Comparator<Order> nullsLast = JComparatorUtils.nullsLast(byAmount);
Comparator<Order> reversed = JComparatorUtils.reversed(byAmount);

List<Order> sorted = JComparatorUtils.sort(orders, multi);                   // 返回新 List，不改原集合
Order richest = JComparatorUtils.max(orders, byAmount);
Order poorest = JComparatorUtils.min(orders, byAmount);
```

### 9.6 JCollectionUtils —— 集合操作

分批、分页、带索引遍历与集合运算。`page` 页码从 1 开始，offset 用 `long` 计算防止溢出。

```java
List<List<Order>> chunks = JCollectionUtils.chunk(orders, 100);              // 每批 100 条
List<Order> page2 = JCollectionUtils.page(orders, 2, 10);                    // 第 2 页，每页 10 条
List<Map.Entry<Integer, Order>> indexed = JCollectionUtils.zipWithIndex(orders);

List<String> left = Arrays.asList("a", "b", "b", "c");
List<String> right = Arrays.asList("b", "d");
JCollectionUtils.union(left, right);                                         // [a, b, c, d] 去重
JCollectionUtils.intersection(left, right);                                  // [b] 去重
JCollectionUtils.difference(left, right);                                    // [a, c] 保留 first 的重复项与顺序
Map<String, Long> freq = JCollectionUtils.frequency(left);                   // {a=1, b=2, c=1}
```

### 9.7 JStreamUtils —— Stream 管道

封装 Stream 的入口、中间操作、终端操作与串行/并行切换。`distinctBy` 使用并发安全集合，并行流下同样可靠。

```java
// 入口：null 集合按空流处理
JStreamUtils.stream(orders)
        .filter(o -> o.getAmount() > 0)
        .map(Order::getAmount)
        .sorted()
        .collect(Collectors.toList());

JStreamUtils.of(1, 2, 3);                                 // Stream.of 的安全版本
JStreamUtils.iterate(1, n -> n + 1, 5);                   // 1,2,3,4,5（Java 8 两参 iterate + limit）
JStreamUtils.generate(Math::random, 10);                  // 10 个随机数

// 声明式链式操作始终返回新流
Stream<Integer> stream = JStreamUtils.stream(Arrays.asList(5, 3, 9, 1, 7));
JStreamUtils.distinctBy(stream, n -> n % 4);              // [5, 3] 按 key 去重，保留首个

// 终端操作
int total = JStreamUtils.sumInt(JStreamUtils.of(1, 2, 3), n -> n);           // 6
int folded = JStreamUtils.mapReduce(JStreamUtils.of(1, 2, 3), n -> n * 10, 0, Integer::sum); // 60
String joined = JStreamUtils.join(JStreamUtils.of("a", "b"), Function.identity(), ","); // "a,b"

// 并行流
JStreamUtils.parallelStream(orders).forEach(o -> { /* ... */ });
JStreamUtils.parallel(JStreamUtils.stream(orders));
JStreamUtils.sequential(JStreamUtils.parallelStream(orders));

// 值管道：一个值依次经过多个函数（因元素类型不同，需显式声明为 Function<?, ?>）
List<Function<?, ?>> steps = Arrays.asList(
        (Function<Integer, Integer>) n -> n + 1,
        (Function<Integer, Integer>) n -> n * 2);
JStreamUtils.pipe(3, steps);                                                 // 8
```

#### 方法引用字段计算

`map` / `mapReduce` / `join` / `distinctBy` / `toMap` 都接受 `Order::getAmount` 这类方法引用，内部走 `Function.apply`。针对"取某个字段再计算"的场景，另有一组基于 `apply()` 的便捷方法，`Collection` 和 `Stream` 都能传：

| 方法 | 说明 |
|------|------|
| `sum(source, Order::getAmount)` | 任意 `Number` 字段求和，返回 `double` |
| `avg(source, Order::getAmount)` | 求平均，空输入返回 0 |
| `maxBy(source, Order::getAmount)` / `minBy(...)` | 按字段取极值，返回 `Optional<Order>`（整个元素） |
| `compute(source, getter, identity, op)` | `apply` 提取字段后用 `BinaryOperator` 归约，支持 BigDecimal 等任意类型 |

```java
class Order {
    private Integer amount;
    private BigDecimal price;
    // getter 省略
}

List<Order> orders = Arrays.asList(
        new Order(10, new BigDecimal("1.5")),
        new Order(20, new BigDecimal("2.5")));

// 方法引用取字段，内部调用 apply 提取后计算
JStreamUtils.sum(orders, Order::getAmount);                  // 30.0
JStreamUtils.sum(orders.stream(), Order::getAmount);         // 30.0，Stream 入参等价
JStreamUtils.avg(orders, Order::getAmount);                  // 15.0
JStreamUtils.maxBy(orders, Order::getAmount).orElse(null);   // amount=20 的 Order
JStreamUtils.minBy(orders.stream(), Order::getAmount).orElse(null);

// 原始类型特化版：getter 返回 int/long/double 时更直接
JStreamUtils.sumInt(orders.stream(), Order::getAmount);      // 30

// compute：apply 提取 + 自定义归约，BigDecimal 精确累加
JStreamUtils.compute(orders, Order::getPrice,
        BigDecimal.ZERO, BigDecimal::add);                   // 4.0

// 空集合与 null 字段：sum/avg 返回 0，maxBy/minBy 返回 Optional.empty()
JStreamUtils.sum(Collections.<Order>emptyList(), Order::getAmount); // 0.0
JStreamUtils.maxBy(Collections.<Order>emptyList(), Order::getAmount); // Optional.empty
```

> 传 `null` 字面量时 `sum(null, ...)` 会因 Stream / Collection 重载二义而编译失败，需写成 `(Collection<Order>) null`。`sum` / `avg` 内部用 `doubleValue()` 转换，大数或高精度金额请用 `compute` + `BigDecimal::add`。

### 9.8 JLambdaKit —— 行为抽象

把后端高频行为模式封装为可复用构件：异常包装、资源管理、When 分支、Result 结果范式、重试、耗时统计、事件分发等。内含 9 个自定义函数式接口、7 个 `Throwing` 系列接口（`wrap()` 转 JDK 原生接口并保留 cause）以及 4 个实体/辅助类。

```java
// 受检异常包装：先声明 Throwing 接口变量，再调用 wrap() 转成 JDK 原生接口
JLambdaKit.ThrowingFunction<String, Integer> throwing = Integer::parseInt;
Function<String, Integer> parse = throwing.wrap();

// 缓存、延迟求值、幂等
JLambdaKit.MemoizedFunction<String, Integer> memo = JLambdaKit.memoize(String::length);
memo.apply("abc"); memo.apply("abc"); memo.size();        // 1
Supplier<Config> lazy = JLambdaKit.lazy(() -> loadConfig()); // 双重检查锁，只初始化一次
Runnable once = JLambdaKit.runOnce(() -> sendMetrics());  // 多次调用只执行一次
JLambdaKit.safeRun(() -> risky());                        // 静默执行，吞掉异常

// using 资源管理：保证资源最终关闭
String result = JLambdaKit.using(
        () -> new FileInputStream("data.txt"),
        in -> readAll(in),
        in -> in.close());

// When 链式分支，消除 if-else
String level = JLambdaKit.<Integer, String>when(score)
        .when(s -> s >= 90, s -> "A")
        .when(s -> s >= 60, s -> "B")
        .otherwise("C");

// Result 结果范式：不靠异常做业务控制
JLambdaKit.Result<Integer> res = JLambdaKit.Result.ok(21)
        .map(n -> n * 2)
        .onSuccess(n -> log.info("value={}", n));
res.orElse(0);                                           // 42

// 带索引遍历、Predicate/Consumer 组合
JLambdaKit.forEachIndexed(names, (name, i) -> System.out.println(i + ": " + name));
Predicate<Integer> positiveEven = JLambdaKit.and(n -> n > 0, n -> n % 2 == 0);
Consumer<String> pipeline = JLambdaKit.chain(logger::info, notifier::send);

// 重试、耗时统计、事件分发
JLambdaKit.retry(3, 200, () -> callRemote());             // 最多 3 次，间隔 200ms
JLambdaKit.retry(3, 200, e -> e instanceof IOException, () -> callRemote()); // 指定重试异常
JLambdaKit.Pair<String, Long> cost = JLambdaKit.cost(() -> heavyTask());
cost.getLeft(); cost.getRight();                         // 结果 + 耗时毫秒

JLambdaKit.Dispatcher<String> dispatcher = new JLambdaKit.Dispatcher<String>()
        .register(logger::info).register(notifier::send);
dispatcher.dispatch("event");                            // 顺序通知全部监听者

// 策略路由、转换器链
JLambdaKit.StrategyRouter<String, Integer> router = new JLambdaKit.StrategyRouter<String, Integer>()
        .register("add", ctx -> ctx.length())
        .defaultStrategy(ctx -> 0);
router.execute("add", "abc");                            // 3

JLambdaKit.MapperChain<String, Integer> chain = new JLambdaKit.MapperChain<String, Integer>()
        .add(s -> s == null ? null : Integer.valueOf(s))
        .add(s -> s.length());
chain.map("42");                                         // 42，第一个成功转换即返回
```

> `JLambdaKit` 的 `Throwing` 接口不能直接强转成 JDK 接口，必须调用 `wrap()`：
> ```java
> JLambdaKit.ThrowingFunction<String, Integer> throwing = Integer::parseInt;
> Function<String, Integer> fn = throwing.wrap();
> ```

### 9.9 JLambda —— 安全函数与多参数

JLambda 提供一组空安全包装：`safeMap`、`safeBiFunction`、`safeFunction` 等，返回 null 或抛 `RuntimeException` 时取默认值，不中断流程。

Java 8 的 `Function` 只接受一个入参，`BiFunction` 固定两个。参数个数不确定时，把参数打包成 `List`，用 `safeListFunction` / `safeApplyList`：

```java
// 单参数安全包装
Function<String, Integer> safeParse = JLambda.safeFunction(Integer::parseInt, -1);
safeParse.apply("42");    // 42
safeParse.apply("bad");   // -1，不抛 NumberFormatException

// 固定两参：safeBiFunction（异常与 null 都回退默认值）
BiFunction<Integer, Integer, Integer> safeDiv = JLambda.safeBiFunction((a, b) -> a / b, 0);
safeDiv.apply(8, 2);      // 4
safeDiv.apply(8, 0);      // 0，ArithmeticException 被兜住

// 多参数：参数打包成 List，用 Function<List<?>, R> 承载
Function<List<?>, Integer> sumAll = args -> {
    int sum = 0;
    for (Object arg : args) {
        sum += ((Number) arg).intValue();
    }
    return sum;
};
JLambda.safeApplyList(Arrays.asList(1, 2, 3), sumAll, 0);         // 6
JLambda.safeApplyList(Arrays.asList(1, "bad", 3), sumAll, 0);     // 0，异常回退默认值

// 也可先包装成 Function 复用
Function<List<?>, Integer> guarded = JLambda.safeListFunction(sumAll, -1);
guarded.apply(Arrays.asList(10, 20));                             // 30
```

> 参数类型不同时（如 `(String, Integer, Boolean)`），用 `List<Object>` 打包并在函数内按下标取值；参数个数固定且较少时，仍推荐 `BiFunction` 或自定义 `@FunctionalInterface`。

### 9.10 同比环比计算 —— JYoYCalculator

「字段引用 + 接口」双模式：数据类实现 `JGrowthRateData` 后直接传 list；或者任意 POJO 传 getter/setter 方法引用，无需实现接口。增长率写回原对象，上期不存在或为 0 时置 null。

#### 接口模式

```java
public class MonthlyData implements JGrowthRateData<YearMonth> {
    // getTimePoint / getValue / getGrowthRate / setGrowthRate / getGranularity
}

List<MonthlyData> data = Arrays.asList(
        new MonthlyData(2023, 5, 100.0),
        new MonthlyData(2024, 5, 125.0));

JYoYCalculator.calculateYearOverYearRatio(data);   // 2024-05 增长率 = 25.0
JYoYCalculator.calculateChainRatio(data);          // 环比
```

#### 字段引用模式（任意 POJO）

```java
class Sale {
    private YearMonth month;
    private Double amount;
    private Double growthRate;
    // getter / setter 省略
}

List<Sale> sales = Arrays.asList(new Sale(YearMonth.of(2024, 1), 100.0), new Sale(YearMonth.of(2024, 2), 150.0));

// 完整版：时间、数值、粒度 getter + 增长率 setter
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate);

// 固定粒度：省去 granularityGetter
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate);

// 自动推断粒度：由 YearMonth → MONTHLY、LocalDate → DAILY
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate);
```

| 方法 | 说明 |
|------|------|
| `calculateChainRatio(list)` | 接口模式环比 |
| `calculateYearOverYearRatio(list)` | 接口模式同比 |
| `calculateChainRatio(list, timeGetter, valueGetter, granularityGetter, rateSetter)` | 字段引用模式环比 |
| `calculateYearOverYearRatio(...)` | 字段引用模式同比，参数同上 |
| `calculateChainRatioFn()` / `calculateYearOverYearRatioFn()` | 返回 `Function<List<D>, List<D>>`，可接入声明式管道 |
| `calculateChainRatio(list, formula)` / `calculateYearOverYearRatio(list, formula)` | 接口模式自定义公式 |
| `calculateChainRatio(list, defaultFunction, formula)` | 接口模式默认值 + 自定义公式 |
| 字段引用模式各重载 | 末尾追加 `formula`，或先 `defaultFunction` 再 `formula` |

#### 默认值初始化

对比期数据缺失（或上期为 0）导致增长率算不出来时，可传 `defaultFunction` 初始化。它是 `Function<D, Double>`，接收当前数据项，返回默认增长率；正常算出增长率的不会调用它。

```java
// 接口模式：首期填 0
JYoYCalculator.calculateChainRatio(data, item -> 0.0);
JYoYCalculator.calculateYearOverYearRatio(data, item -> 0.0);

// 字段引用模式：按当前值初始化，完整粒度版
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        sale -> 0.0);

// 固定粒度 / 自动推断版同样有带 defaultFunction 的重载
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate, sale -> 0.0);
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate, sale -> 0.0);
```

#### 自定义公式

默认口径是 `(current - previous) / previous * 100`，对应常量 `JGrowthRateFormula.STANDARD`。需要改成绝对差值、倍数等口径时，传 `JGrowthRateFormula`：`apply(current, previous)` 的两个参数分别是当期值和对比期值。对比期缺失或上期为 0 时公式不会被调用，此时仍可叠加 `defaultFunction`。

```java
// 接口模式：绝对差值 / 倍数
JYoYCalculator.calculateChainRatio(data, (current, previous) -> current - previous);
JYoYCalculator.calculateYearOverYearRatio(data, (current, previous) -> current / previous);

// 接口模式：默认值 + 公式
JYoYCalculator.calculateChainRatio(data, item -> 0.0, (current, previous) -> current - previous);

// 字段引用模式：完整粒度版
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        (current, previous) -> current - previous);

// 固定粒度 / 自动推断版同样支持
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        (current, previous) -> current - previous);
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
        (current, previous) -> current - previous);

// 放进声明式管道
Function<List<MonthlyData>, List<MonthlyData>> fn =
        JYoYCalculator.calculateChainRatioFn((current, previous) -> current - previous);
```

> 顺序固定为 `defaultFunction` 在前、`formula` 在后；两个函数可单独传，也可一起传。

> 一组数据可混合不同粒度，内部按粒度分组独立计算；`DAILY`/`WEEKLY`/`MONTHLY`/`QUARTERLY`/`YEARLY` 均支持。

### 9.11 JQuickRow 时间类型与通用转换

`JQuickRow` 新增 `LocalDate`、`LocalTime`、`LocalDateTime`、`ZonedDateTime`、`Instant` 五类便捷读取方法，每种都提供四种形式：直接读取、带默认值、带格式 pattern、带自定义转换函数。`JValueConvertFunction<T>` 是通用函数式转换接口，不局限于时间类型；基础 getter 也已支持它。

#### 时间类型便捷方法

```java
JQuickRow row = new JQuickRow();
row.put("birthday", "2024-02-03");
row.put("createdAt", "2024-02-03 11:22:33");
row.put("instant", "2024-02-03T03:22:33Z");

LocalDate birthday = row.getLocalDate("birthday");
LocalTime fallbackTime = row.getLocalTime("missing", LocalTime.MIDNIGHT);
LocalDateTime createdAt = row.getLocalDateTime("createdAt", "yyyy-MM-dd HH:mm:ss");
ZonedDateTime zoned = row.getZonedDateTime("createdAt", "yyyy-MM-dd HH:mm:ss");
Instant instant = row.getInstant("instant");
```

支持直接存放 `java.time` 对象，也支持 `Date`/`Calendar`、`Instant`、ISO 字符串以及常见 `java.sql` 日期时间类型；解析失败返回 `null`，带默认值时返回默认值。

#### 通用函数式转换

```java
JValueConvertFunction<Integer> toInt = value -> Integer.parseInt(value.toString());

Integer age = row.getObject("age", toInt);
String ageText = row.getString("age", value -> value.toString(), "N/A");
Long id = row.getLong("id", value -> Long.valueOf(value.toString()), 0L);
Boolean active = row.getBoolean("active", value -> "1".equals(value.toString()), Boolean.FALSE);
Date created = row.getDate("createdAt", value -> Date.from(
        LocalDateTime.parse(value.toString())
                .atZone(ZoneId.systemDefault()).toInstant()));

// 通用 getAs 入口，可转换任意类型
User user = row.getAs("user", value -> User.from(value.toString()));
```

`getObject`、`getString`、`getInt`、`getLong`、`getDouble`、`getBoolean`、`getDate` 都新增了 `(column, converter)` 与 `(column, converter, defaultValue)` 重载。列为 `null`、转换器返回 `null` 或转换器抛异常时，无默认值返回 `null`，有默认值则返回默认值。
