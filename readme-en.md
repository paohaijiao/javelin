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

- [Chapter One: Overview](#chapter-one-overview)
    - [Core Modules](#core-modules)
- [Chapter Two: Quick Start](#chapter-two-quick-start)
    - [Requirements](#requirements)
    - [Maven Dependency](#maven-dependency)
- [Chapter Three: Core](#chapter-three-core)
    - [JEvaluator Function Reference](#jevaluator-function-reference)
        - [Type Conversion Functions](#type-conversion-functions)
            - [toInteger](#1-tointeger-function)
            - [toDouble](#2-todouble-function)
            - [toFloat](#3-tofloat-function)
            - [toString](#4-tostring-function)
            - [parseToDate](#5-parsetodate-function)
        - [Math Functions](#math-functions)
            - [ceil](#1-ceil-function)
            - [floor](#2-floor-function)
            - [round](#3-round-function)
            - [sum](#4-sum-function)
            - [max](#5-max-function)
            - [min](#6-min-function)
            - [avg](#7-avg-function)
        - [String Functions](#string-functions)
            - [toLower](#1-tolower-function)
            - [toUpper](#2-toupper-function)
            - [contains](#3-contains-function)
            - [join](#4-join-function)
            - [split](#5-split-function)
            - [substring](#6-substring-function)
            - [replace](#7-replace-function)
            - [startsWith](#8-startswith-function)
            - [endsWith](#9-endswith-function)
        - [Date Functions](#date-functions)
            - [dateFormat](#1-dateformat-function)
        - [Collection Functions](#collection-functions)
            - [length](#1-length-function)
            - [trans](#2-trans-function)
        - [✨ Custom Functions](#custom-functions)  <!-- 已更换图标 -->
    - [Tree Function Reference](#tree-function-reference)
        - [Build Tree](#build-tree)
        - [Access Tree](#access-tree-by-custom-method)
- [Chapter Four: Resource](#chapter-four-resource)
    - [File Loading](#load-the-file-to-string)
    - [Profile Loading](#load-the-spring-profiles)
- [Chapter Five: Provider](#chapter-five-provider)
- [Chapter Six: Scan](#chapter-six-scan)
- [Chapter Seven: Event](#chapter-seven-event)
    - [Event Service](#1-define-a-eventservice)
    - [Event Definition](#2-define-a-event)
    - [Event Publishing](#3-public-an-event)
- [Chapter Eight: Internationalization (i18n)](#chapter-eight-internationalization-i18n)
    - [Resource File Convention](#1-resource-file-convention)
    - [Usage](#2-usage)
    - [Lookup Order](#3-lookup-order)
    - [Switching Language](#4-switching-language)
    - [Global Configuration](#5-global-configuration)
    - [SPI Extension Points](#6-spi-extension-points)
    - [Notes](#7-notes)
- [Chapter Nine: Functional Utilities](#chapter-nine-functional-utilities)
    - [JNumberUtils - Numeric Operations](#91-jnumberutils---numeric-operations)
    - [JMapperUtil - List Mapping](#92-jmapperutil---list-mapping)
    - [JLambdaFunction - Function Composition](#93-jlambdafunction---function-composition)
    - [JCollectorUtils - Statistical Collectors](#94-jcollectorutils---statistical-collectors)
    - [JComparatorUtils - Comparator Building](#95-jcomparatorutils---comparator-building)
    - [JCollectionUtils - Collection Operations](#96-jcollectionutils---collection-operations)
    - [JStreamUtils - Stream Pipelines](#97-jstreamutils---stream-pipelines)
        - [Method Reference Field Calculation](#method-reference-field-calculation)
    - [JLambdaKit - Behavior Abstraction](#98-jlambdakit---behavior-abstraction)
    - [JLambda - Safe Functions and Multiple Arguments](#99-jlambda---safe-functions-and-multiple-arguments)
    - [YoY / MoM Calculation - JYoYCalculator](#910-yoy--mom-calculation---jyoycalculator)
    - [JQuickRow Temporal Types and Generic Conversion](#911-jquickrow-temporal-types-and-generic-conversion)

## Chapter One：Overview

```string
    javelin is a streamlined, high-performance java framework designed to accelerate 
backend development with minimal overhead. named for its speed and precision, 
javelin provides essential infrastructure components without the bloat of full-stack solutions.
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

## Chapter Two: Quick Start

### Requirements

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

## Chapter Three: Core

### JEvaluator Function Reference

#### Basic Usage Pattern

```string
All JEvaluator functions follow the same basic usage pattern:
```

```java
List<Object> args = new ArrayList<>();
args.add(argument1);
args.add(argument2);
Object result = JEvaluator.evaluateFunction(JMethodEnums.[functionName].getMethod(), args);
```

## 📊 Type Conversion Functions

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

### parseToDate function

## 🔢 Math Functions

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

## 🔤 String Functions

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

## 📅 Date Functions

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

## ✨ Collection Functions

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

## 📦 Custume Functions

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

## Tree Function Reference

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

2. access tree by specific method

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

## Chapter Four: Resource

1. load the file to string

```java
        JReader fileReader = new JFileReader("data/rule.txt");
        JAdaptor context = new JAdaptor(fileReader);
        System.out.println(context.getRuleContent());
```

2. load the spring profiles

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

## Chapter Five: Provider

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

## Chapter Six: Scan

```java
        JAnnotationConfigApplicationContext context =
                new JAnnotationConfigApplicationContext("com.github.paohaijiao");
        JUserRule userService = context.getBean("jUserRule", JUserRule.class);
        System.out.println(userService.findUser(1L));
```

## Chapter Sevent: Event

#### 1.define a EventService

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

#### 2.define a Event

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

#### 3. public an event

```java
 JEventSupportedApplicationContext context = new JEventSupportedApplicationContext("com.github.paohaijiao.test");
 System.out.println("Registered beans: " );
 ParentEventService service = context.getBean("parentEventService", ParentEventService.class);
 context.publishEvent(new AnotherTestEvent(context, "Child Message"));
```

## Chapter Eight: Internationalization (i18n)

javelin's i18n follows the same **package-level bundle + hierarchical fallback** model as `Messages`:

- Resource files are stored by Java package; **all classes in the same package share one bundle**;
- A `key` is a hand-written business semantic string, **never auto-generated from class or field names**;
- Lookup starts at the package of `refClass`, **nearest match wins**, and on a miss walks up parent packages before falling back to the global bundle;
- When nothing matches at any level, the raw `key` is returned with a DEBUG log, **no exception is thrown**.

### 1. Resource File Convention

Create directories under `src/main/resources` following the package path and add `messages_{locale}.properties`:

```text
src/main/resources/
└── com/github/paohaijiao/util/
    ├── messages_zh_CN.properties
    └── messages_en_US.properties
```

`com/github/paohaijiao/util/messages_zh_CN.properties`:

```properties
# Shared within the package, keys are maintained by hand
welcome=欢迎使用 javelin
greeting=你好，{0}！当前共有 {1} 个任务
```

`com/github/paohaijiao/util/messages_en_US.properties`:

```properties
welcome=Welcome to javelin
greeting=Hello {0}! You have {1} tasks
```

> Files must be saved as **UTF-8**; non-ASCII text can be written directly, no `\uXXXX` escaping needed.

### 2. Usage

```java
// 1. Text from the caller's own package: refClass is only used to locate the package
String text = Messages.getString(JQuickStringUtils.class, "welcome");

// 2. With placeholders (JDK MessageFormat syntax {0} {1})
String greeting = Messages.getString(JQuickStringUtils.class, "greeting", "Alice", 3);
// result: Hello Alice! You have 3 tasks

// 3. Package-only overload
Package pkg = JQuickStringUtils.class.getPackage();
String fromPackage = Messages.getString(pkg, "greeting", "Bob", 5);

// 4. Missing key returns the raw key, no exception
String raw = Messages.getString(JQuickStringUtils.class, "not.exists.key");
// result: not.exists.key

// 5. Clear the bundle cache (hot-reload language packs or test isolation)
Messages.clearCache();
```

| Method | Description |
|--------|-------------|
| `Messages.getString(Class<?> refClass, String key)` | Gets text from the package of `refClass` |
| `Messages.getString(Class<?> refClass, String key, Object... args)` | Same, with `{0}`, `{1}` placeholders replaced |
| `Messages.getString(Package pkg, String key, Object... args)` | Gets text by package |
| `Messages.clearCache()` | Clears the bundle cache |

### 3. Lookup Order

Assume `JQuickStringUtils` is in `com.github.paohaijiao.util` with Locale `zh_CN`:

```text
com.github.paohaijiao.util.messages_zh_CN   ① nearest match, return immediately on hit
com.github.paohaijiao.messages_zh_CN        ② miss, walk up to parent package
com.github.messages_zh_CN                   ③
com.messages_zh_CN                          ④ up to the top-level package
i18n/messages_zh                            ⑤ global fallback bundle
─────────────────────────────────────────────
no match anywhere → return raw key + DEBUG log, no exception
```

### 4. Switching Language

`Messages` reuses the Locale setting of `I18nUtils`; both share one language environment, so existing code needs no changes:

```java
I18nUtils.setLocale(Locale.SIMPLIFIED_CHINESE);
System.out.println(Messages.getString(JQuickStringUtils.class, "welcome"));  // 欢迎使用 javelin

I18nUtils.setLocale(Locale.US);
System.out.println(Messages.getString(JQuickStringUtils.class, "welcome"));  // Welcome to javelin

// thread-level Locale cleanup
I18nUtils.clearThreadLocale();
```

> The bundle cache key is `(package name, Locale)`, so switching language only changes the key and is naturally isolated - no manual refresh needed.

### 5. Global Configuration

```java
// Disable hierarchical fallback: only check the package of refClass, then go straight to the global fallback. Default true
I18nConfig.setEnablePackageLookup(false);

// Change the global fallback bundle name, default i18n/messages
I18nConfig.setFallbackBundleName("i18n/global-messages");

// Restore all defaults
I18nConfig.reset();
```

| Config | Default | Description |
|--------|---------|-------------|
| `enablePackageLookup` | `true` | Whether to walk up parent packages on a miss |
| `fallbackBundleName` | `i18n/messages` | Global fallback bundle name |

### 6. SPI Extension Points

#### ① PackageLookupSPI - custom package traversal strategy

```java
// parent-first: useful when "parent packages uniformly override child package text"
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

#### ② BundleLoaderSPI - custom resource loading

Switch the text source to a database, config center, or remote service:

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

> Convention: return `null` when a resource is not found, do not throw `MissingResourceException`; `Messages` decides whether to keep walking up or use the fallback.

#### ③ Registration

1. **Explicit registration** (highest priority): `I18nConfig.setPackageLookupSPI(...)` / `I18nConfig.setBundleLoaderSPI(...)`;
2. **SPI auto-discovery**: create a file under `src/main/resources/META-INF/services/` named after the fully qualified interface name, containing the fully qualified implementation class name:

```text
src/main/resources/META-INF/services/com.github.paohaijiao.i18n.spi.BundleLoaderSPI
```

```text
com.example.mybatis.DatabaseBundleLoaderSPI
```

### 7. Notes

- **Nearest-match may not match the "parent uniformly overrides children" expectation**: when parent and child packages share a key, the child wins; register a parent-first `PackageLookupSPI` to reverse this.
- **A `messages.properties` (no locale suffix) in a package becomes the last candidate for every locale** - standard JDK semantics, easy to overlook.
- **Packages that miss are not cached**: only successfully loaded bundles are cached; packages with missing keys are probed again every time, adding overhead for deep package hierarchies with frequent misses.
- **The cache uses `SoftReference`**: it can be GC'd and reloaded under memory pressure, the price paid to prevent classloader leaks.
- **`Locale` is shared with `I18nUtils`**: intentionally designed for backward compatibility; language cannot be set independently of `I18nUtils`.
- **Backward compatible**: all original `I18nUtils` APIs (`getMessage` / `containsKey` / `getKeys` / `clearCache`, etc.) are kept; `Messages` is a new entry point and existing calls need no changes.

## Chapter Nine: Functional Utilities

Eight new utility classes live in `com.github.paohaijiao.lamda`. All are pure JDK 8 with no third-party dependencies and expose static methods only. Shared conventions: null/empty inputs yield empty collections or empty maps (never null), and required arguments are checked with `Objects.requireNonNull`.

### 9.1 JNumberUtils - Numeric Operations

Varargs arithmetic and collection aggregation, each with `int` / `long` / `double` variants. Subtraction and division treat the first non-null element as the minuend/dividend; empty collections return 0 for sum/subtract and 1 for product/divide; a zero divisor throws `ArithmeticException`.

```java
// varargs arithmetic
int s = JNumberUtils.sum(1, 2, 3);            // 6
int d = JNumberUtils.subtract(10, 2, 3);      // 5
int p = JNumberUtils.product(2, 3, 4);        // 24
double q = JNumberUtils.divide(24, 2, 3);     // 4.0
int c = JNumberUtils.clamp(9, 0, 5);          // 5
double r = JNumberUtils.round(1.235, 2);      // 1.24 (HALF_UP)

// collection aggregation with a value extractor
List<Order> orders = Arrays.asList(
        new Order("north", 120), new Order("south", 80));
int total = JNumberUtils.sum(orders, Order::getAmount);              // 200
long totalLong = JNumberUtils.sumAsLong(orders, o -> o.getAmount()); // 200L
double avg = JNumberUtils.avgAsDouble(orders, Order::getAmount);     // 100.0
int diff = JNumberUtils.subtract(orders, Order::getAmount);          // 40 (120 - 80)
int gap = JNumberUtils.range(orders, Order::getAmount);              // 40
double median = JNumberUtils.median(orders, o -> (double) o.getAmount());
double stdDev = JNumberUtils.stdDev(orders, o -> (double) o.getAmount());

// grouping, top/bottom N
Map<String, Integer> byRegion = JNumberUtils.groupSum(orders, Order::getRegion, Order::getAmount);
Map<String, Integer> productByRegion = JNumberUtils.groupProduct(orders, Order::getRegion, Order::getAmount);
List<Integer> top2 = JNumberUtils.topN(orders, Order::getAmount, 2);    // [120, 80]
List<Integer> bottom1 = JNumberUtils.bottomN(orders, Order::getAmount, 1);

// field method references: use the Field series when the getter returns Integer/Double/BigDecimal
double sum2 = JNumberUtils.sumField(orders, Order::getAmount);        // 200.0
double avg2 = JNumberUtils.avgField(orders, Order::getAmount);        // 100.0
Order maxOrder = JNumberUtils.maxField(orders, Order::getAmount);     // Order with the largest amount
Order minOrder = JNumberUtils.minField(orders, Order::getAmount);
// computeField: apply a getter, then reduce with a BinaryOperator (precise BigDecimal accumulation)
Integer total2 = JNumberUtils.computeField(orders, Order::getAmount, 0, Integer::sum);
```

> `sum` / `sumAsLong` etc. use `ToIntFunction`/`ToLongFunction`, so the getter must return the matching primitive or wrapper. `sumField` / `avgField` / `maxField` / `minField` / `computeField` use `Function<T, ? extends Number>`, accepting any getter returning a `Number`. A null field value is treated as 0.

### 9.2 JMapperUtil - List Mapping

Declarative transformations over `List`, with the same semantics as `Stream.map`. Null/empty lists return an empty collection; a null mapper throws `NPE`.

```java
List<String> words = Arrays.asList("a", "bb", "ccc");

JMapperUtil.map(words, String::length);                       // [1, 2, 3]
JMapperUtil.mapList(words, String::length);                   // alias of map
JMapperUtil.map(words, w -> w.length() > 1, String::toUpperCase); // filter first: [BB, CCC]
JMapperUtil.mapNotNull(words, w -> w.length() > 2 ? w : null); // [ccc], drops null mapper results
JMapperUtil.mapToSet(words, String::length);                  // [1, 2, 3]
JMapperUtil.mapToMap(words, String::length, Function.identity(),
                (first, second) -> first + second);            // merge duplicate keys
JMapperUtil.groupBy(words, String::length);                    // {1=[a], 2=[bb], 3=[ccc]}
JMapperUtil.flatMap(words, w -> Arrays.asList(w.split("")));
JMapperUtil.join(words, Function.identity(), ",");            // "a,bb,ccc"

// null elements are passed to the mapper unchanged, so handle them yourself
JMapperUtil.map(Arrays.asList("a", null), w -> w == null ? 0 : w.length()); // [1, 0]

JMapperUtil.mapIfPresent(Optional.of("42"), Integer::parseInt); // Optional[42]
JMapperUtil.mapOrElse(Optional.<String>empty(), Integer::parseInt, 0); // 0
```

> Note: `map` passes null elements to the mapper, just like `Stream.map`. If the mapper cannot accept null, use the overload with a `Predicate` to filter first.

### 9.3 JLambdaFunction - Function Composition

Wrappers around `Function` / `Predicate` for exception fallbacks, branching, composition and memoization.

```java
Function<String, Integer> parse = JLambdaFunction.safe(Integer::parseInt, -1);
parse.apply("abc");                                   // -1 when result is null or mapper throws

Function<String, Optional<Integer>> opt = JLambdaFunction.optional(Integer::parseInt);
Function<Integer, String> branch = JLambdaFunction.ifElse(n -> n > 0,
        n -> "positive: " + n, n -> "non-positive: " + n);
Predicate<Integer> positive = JLambdaFunction.not(n -> n <= 0);

List<Function<?, ?>> funcs = Arrays.asList(
        (Function<Integer, Integer>) n -> n + 1,
        (Function<Integer, Integer>) n -> n * 2);
JLambdaFunction.<Integer, Integer>andThen(funcs).apply(3); // ((3+1)*2) = 8
JLambdaFunction.<Integer, Integer>compose(funcs).apply(3); // ((3*2)+1) = 7, reverse order

AtomicInteger calls = new AtomicInteger();
Function<Integer, Integer> cached = JLambdaFunction.memoize(n -> {
    calls.incrementAndGet();
    return n * n;
});
cached.apply(4); cached.apply(4); calls.get();         // 1, same input computed once
```

### 9.4 JCollectorUtils - Statistical Collectors

Statistical `Collector` factories plus null-safe convenience methods that aggregate a `Collection` directly. Result maps preserve insertion order via `LinkedHashMap`.

```java
// collector factories, used with Stream.collect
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

// convenience methods: pass a Collection directly
Map<String, Integer> sum2 = JCollectorUtils.sumIntBy(orders, Order::getRegion, Order::getAmount);
Map<String, Double> avg2 = JCollectorUtils.avgBy(orders, Order::getRegion, o -> (double) o.getAmount());
Map<String, Order> maxPerRegion = JCollectorUtils.maxValueBy(orders, Order::getRegion,
        Comparator.comparingInt(Order::getAmount));
List<Order> unique = JCollectorUtils.distinct(orders, Order::getOrderNo);
```

### 9.5 JComparatorUtils - Comparator Building

Field-based comparators, multi-field chaining, null safety and direction switching. Every return type is a concrete `Comparator<T>` with no unchecked casts.

```java
Comparator<Order> byAmount = JComparatorUtils.by(Order::getAmount);          // Comparable field, ascending
Comparator<Order> byAmountDesc = JComparatorUtils.byDesc(Order::getAmount);
Comparator<Order> byInt = JComparatorUtils.byInt(Order::getAmount);          // primitive field
Comparator<Order> multi = JComparatorUtils.chain(
        JComparatorUtils.by(Order::getRegion),
        JComparatorUtils.byDesc(Order::getAmount));                          // region, then amount desc
Comparator<Order> nullsLast = JComparatorUtils.nullsLast(byAmount);
Comparator<Order> reversed = JComparatorUtils.reversed(byAmount);

List<Order> sorted = JComparatorUtils.sort(orders, multi);                   // new list, input unchanged
Order richest = JComparatorUtils.max(orders, byAmount);
Order poorest = JComparatorUtils.min(orders, byAmount);
```

### 9.6 JCollectionUtils - Collection Operations

Chunking, pagination, index zip and set operations. `page` uses 1-based page numbers and a `long` offset to avoid overflow.

```java
List<List<Order>> chunks = JCollectionUtils.chunk(orders, 100);              // 100 items per chunk
List<Order> page2 = JCollectionUtils.page(orders, 2, 10);                    // page 2, size 10
List<Map.Entry<Integer, Order>> indexed = JCollectionUtils.zipWithIndex(orders);

List<String> left = Arrays.asList("a", "b", "b", "c");
List<String> right = Arrays.asList("b", "d");
JCollectionUtils.union(left, right);                                         // [a, b, c, d], deduplicated
JCollectionUtils.intersection(left, right);                                  // [b], deduplicated
JCollectionUtils.difference(left, right);                                    // [a, c], keeps duplicates and order from first
Map<String, Long> freq = JCollectionUtils.frequency(left);                   // {a=1, b=2, c=1}
```

### 9.7 JStreamUtils - Stream Pipelines

Wrappers for stream sources, intermediate/terminal operations and sequential/parallel switching. `distinctBy` uses a concurrent set, so it is safe with parallel streams.

```java
// sources: a null collection becomes an empty stream
JStreamUtils.stream(orders)
        .filter(o -> o.getAmount() > 0)
        .map(Order::getAmount)
        .sorted()
        .collect(Collectors.toList());

JStreamUtils.of(1, 2, 3);                                 // null-safe Stream.of
JStreamUtils.iterate(1, n -> n + 1, 5);                   // 1,2,3,4,5 (Java 8 two-arg iterate + limit)
JStreamUtils.generate(Math::random, 10);                  // 10 random values

// declarative operations always return a new stream
Stream<Integer> stream = JStreamUtils.stream(Arrays.asList(5, 3, 9, 1, 7));
JStreamUtils.distinctBy(stream, n -> n % 4);              // [5, 3], first item per key wins

// terminal operations
int total = JStreamUtils.sumInt(JStreamUtils.of(1, 2, 3), n -> n);           // 6
int folded = JStreamUtils.mapReduce(JStreamUtils.of(1, 2, 3), n -> n * 10, 0, Integer::sum); // 60
String joined = JStreamUtils.join(JStreamUtils.of("a", "b"), Function.identity(), ","); // "a,b"

// parallel streams
JStreamUtils.parallelStream(orders).forEach(o -> { /* ... */ });
JStreamUtils.parallel(JStreamUtils.stream(orders));
JStreamUtils.sequential(JStreamUtils.parallelStream(orders));

// value pipeline: apply functions in sequence to one value
// element types differ at each step, so declare the list as Function<?, ?>
List<Function<?, ?>> steps = Arrays.asList(
        (Function<Integer, Integer>) n -> n + 1,
        (Function<Integer, Integer>) n -> n * 2);
JStreamUtils.pipe(3, steps);                                                 // 8
```

#### Method Reference Field Calculation

`map` / `mapReduce` / `join` / `distinctBy` / `toMap` all accept method references such as `Order::getAmount`, applying the function internally. For the common "extract a field, then calculate" case there is a dedicated group built on `apply()`, accepting either `Collection` or `Stream`:

| Method | Description |
|--------|-------------|
| `sum(source, Order::getAmount)` | Sums any `Number` field, returns `double` |
| `avg(source, Order::getAmount)` | Average, returns 0 for empty input |
| `maxBy(source, Order::getAmount)` / `minBy(...)` | Extremum by field, returns `Optional<Order>` (the whole element) |
| `compute(source, getter, identity, op)` | `apply` a getter, then reduce with a `BinaryOperator`; supports BigDecimal and any other type |

```java
class Order {
    private Integer amount;
    private BigDecimal price;
    // getters omitted
}

List<Order> orders = Arrays.asList(
        new Order(10, new BigDecimal("1.5")),
        new Order(20, new BigDecimal("2.5")));

// method reference field extraction, applied internally before calculation
JStreamUtils.sum(orders, Order::getAmount);                  // 30.0
JStreamUtils.sum(orders.stream(), Order::getAmount);         // 30.0, Stream overload is equivalent
JStreamUtils.avg(orders, Order::getAmount);                  // 15.0
JStreamUtils.maxBy(orders, Order::getAmount).orElse(null);   // Order with amount = 20
JStreamUtils.minBy(orders.stream(), Order::getAmount).orElse(null);

// primitive-specialized variants: use these when the getter returns int/long/double
JStreamUtils.sumInt(orders.stream(), Order::getAmount);      // 30

// compute: apply + custom reduction, precise BigDecimal accumulation
JStreamUtils.compute(orders, Order::getPrice,
        BigDecimal.ZERO, BigDecimal::add);                   // 4.0

// empty collection and null fields: sum/avg return 0, maxBy/minBy return Optional.empty()
JStreamUtils.sum(Collections.<Order>emptyList(), Order::getAmount); // 0.0
JStreamUtils.maxBy(Collections.<Order>emptyList(), Order::getAmount); // Optional.empty
```

> A null literal such as `sum(null, ...)` is ambiguous between the Stream and Collection overloads - cast it to `(Collection<Order>) null`. `sum` / `avg` convert via `doubleValue()`; for large numbers or high-precision money use `compute` with `BigDecimal::add`.

### 9.8 JLambdaKit - Behavior Abstraction

Wraps high-frequency backend patterns as reusable building blocks: exception wrapping, resource management, `When` branching, the `Result` pattern, retry, timing and event dispatch. It ships 9 custom functional interfaces, 7 `Throwing` interfaces (`wrap()` converts to a JDK interface while preserving the cause) and 4 entity/helper classes.

```java
// checked exceptions: declare the Throwing interface, then call wrap()
JLambdaKit.ThrowingFunction<String, Integer> throwing = Integer::parseInt;
Function<String, Integer> parse = throwing.wrap();

// caching, lazy init, idempotent execution
JLambdaKit.MemoizedFunction<String, Integer> memo = JLambdaKit.memoize(String::length);
memo.apply("abc"); memo.apply("abc"); memo.size();        // 1
Supplier<Config> lazy = JLambdaKit.lazy(() -> loadConfig()); // double-checked locking, initialized once
Runnable once = JLambdaKit.runOnce(() -> sendMetrics());  // runs only once
JLambdaKit.safeRun(() -> risky());                        // silent execution, swallows exceptions

// using: always closes the resource
String result = JLambdaKit.using(
        () -> new FileInputStream("data.txt"),
        in -> readAll(in),
        in -> in.close());

// When chain, replacing if-else
String level = JLambdaKit.<Integer, String>when(score)
        .when(s -> s >= 90, s -> "A")
        .when(s -> s >= 60, s -> "B")
        .otherwise("C");

// Result pattern: no exceptions for business control flow
JLambdaKit.Result<Integer> res = JLambdaKit.Result.ok(21)
        .map(n -> n * 2)
        .onSuccess(n -> log.info("value={}", n));
res.orElse(0);                                           // 42

// indexed iteration, predicate/consumer composition
JLambdaKit.forEachIndexed(names, (name, i) -> System.out.println(i + ": " + name));
Predicate<Integer> positiveEven = JLambdaKit.and(n -> n > 0, n -> n % 2 == 0);
Consumer<String> pipeline = JLambdaKit.chain(logger::info, notifier::send);

// retry, timing, event dispatch
JLambdaKit.retry(3, 200, () -> callRemote());             // up to 3 attempts, 200ms interval
JLambdaKit.retry(3, 200, e -> e instanceof IOException, () -> callRemote()); // retry selected exceptions
JLambdaKit.Pair<String, Long> cost = JLambdaKit.cost(() -> heavyTask());
cost.getLeft(); cost.getRight();                         // result + elapsed milliseconds

JLambdaKit.Dispatcher<String> dispatcher = new JLambdaKit.Dispatcher<String>()
        .register(logger::info).register(notifier::send);
dispatcher.dispatch("event");                            // notify all listeners in order

// strategy router, mapper chain
JLambdaKit.StrategyRouter<String, Integer> router = new JLambdaKit.StrategyRouter<String, Integer>()
        .register("add", ctx -> ctx.length())
        .defaultStrategy(ctx -> 0);
router.execute("add", "abc");                            // 3

JLambdaKit.MapperChain<String, Integer> chain = new JLambdaKit.MapperChain<String, Integer>()
        .add(s -> s == null ? null : Integer.valueOf(s))
        .add(s -> s.length());
chain.map("42");                                         // 42, first successful mapper wins
```

> A `Throwing` interface cannot be cast directly to a JDK interface - call `wrap()`:
> ```java
> JLambdaKit.ThrowingFunction<String, Integer> throwing = Integer::parseInt;
> Function<String, Integer> fn = throwing.wrap();
> ```

### 9.9 JLambda - Safe Functions and Multiple Arguments

JLambda provides null-safe wrappers: `safeMap`, `safeBiFunction`, `safeFunction`, etc. They return a default value when the function yields null or throws a `RuntimeException`, without interrupting the flow.

Java 8's `Function` accepts one argument and `BiFunction` is fixed at two. When the argument count varies, pack the arguments into a `List` and use `safeListFunction` / `safeApplyList`:

```java
// single-argument safe wrapper
Function<String, Integer> safeParse = JLambda.safeFunction(Integer::parseInt, -1);
safeParse.apply("42");    // 42
safeParse.apply("bad");   // -1, no NumberFormatException thrown

// fixed two arguments: safeBiFunction (falls back on exceptions and null)
BiFunction<Integer, Integer, Integer> safeDiv = JLambda.safeBiFunction((a, b) -> a / b, 0);
safeDiv.apply(8, 2);      // 4
safeDiv.apply(8, 0);      // 0, ArithmeticException swallowed

// multiple arguments: pack into a List, carried by Function<List<?>, R>
Function<List<?>, Integer> sumAll = args -> {
    int sum = 0;
    for (Object arg : args) {
        sum += ((Number) arg).intValue();
    }
    return sum;
};
JLambda.safeApplyList(Arrays.asList(1, 2, 3), sumAll, 0);         // 6
JLambda.safeApplyList(Arrays.asList(1, "bad", 3), sumAll, 0);     // 0, fallback on exception

// or wrap once into a reusable Function
Function<List<?>, Integer> guarded = JLambda.safeListFunction(sumAll, -1);
guarded.apply(Arrays.asList(10, 20));                             // 30
```

> For heterogeneous arguments such as `(String, Integer, Boolean)`, use a `List<Object>` and read by index inside the function. When the argument count is fixed and small, prefer `BiFunction` or a custom `@FunctionalInterface`.

### 9.10 YoY / MoM Calculation - JYoYCalculator

Modeled on `JTreeUtil`'s "field reference + interface" dual mode: a data class implements `JGrowthRateData` and you pass just the list, or any POJO passes getter/setter method references without implementing anything. The growth rate is written back to the original object; when the previous period is missing or zero it is set to null.

#### Interface Mode

```java
public class MonthlyData implements JGrowthRateData<YearMonth> {
    // getTimePoint / getValue / getGrowthRate / setGrowthRate / getGranularity
}

List<MonthlyData> data = Arrays.asList(
        new MonthlyData(2023, 5, 100.0),
        new MonthlyData(2024, 5, 125.0));

JYoYCalculator.calculateYearOverYearRatio(data);   // 2024-05 growth = 25.0
JYoYCalculator.calculateChainRatio(data);          // month-over-month
```

#### Field Reference Mode (any POJO)

```java
class Sale {
    private YearMonth month;
    private Double amount;
    private Double growthRate;
    // getters / setters omitted
}

List<Sale> sales = Arrays.asList(
        new Sale(YearMonth.of(2024, 1), 100.0),
        new Sale(YearMonth.of(2024, 2), 150.0));

// full form: time, value, granularity getters + growth-rate setter
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate);

// fixed granularity: granularityGetter omitted
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate);

// auto-detect granularity: YearMonth → MONTHLY, LocalDate → DAILY
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate);
```

| Method | Description |
|--------|-------------|
| `calculateChainRatio(list)` | MoM, interface mode |
| `calculateYearOverYearRatio(list)` | YoY, interface mode |
| `calculateChainRatio(list, timeGetter, valueGetter, granularityGetter, rateSetter)` | MoM, field reference mode |
| `calculateYearOverYearRatio(...)` | YoY, field reference mode, same arguments |
| `calculateChainRatioFn()` / `calculateYearOverYearRatioFn()` | Returns `Function<List<D>, List<D>>` for declarative pipelines |
| `calculateChainRatio(list, formula)` / `calculateYearOverYearRatio(list, formula)` | Custom formula, interface mode |
| `calculateChainRatio(list, defaultFunction, formula)` | Interface mode with default value and custom formula |
| All field-reference overloads | Accept `formula` at the end, or `defaultFunction` followed by `formula` |

#### Default Value Initialization

When the comparison period is missing (or the previous value is zero) and the growth rate cannot be computed, pass a `defaultFunction` to initialize it. It is a `Function<D, Double>` receiving the current item and returning the default rate; items with a valid comparison never call it.

```java
// interface mode: fill the first period with 0
JYoYCalculator.calculateChainRatio(data, item -> 0.0);
JYoYCalculator.calculateYearOverYearRatio(data, item -> 0.0);

// field reference mode: initialize from the current value, full granularity form
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        sale -> 0.0);

// fixed-granularity and auto-detect overloads also accept defaultFunction
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate, sale -> 0.0);
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate, sale -> 0.0);
```

#### Custom Formula

The default formula is `(current - previous) / previous * 100`, exposed as `JGrowthRateFormula.STANDARD`. To use a different definition (absolute difference, ratio, etc.), pass a `JGrowthRateFormula`: `apply(current, previous)` receives the current value and the comparison-period value. The formula is not called when the comparison period is missing or the previous value is zero; `defaultFunction` can still be combined with it.

```java
// interface mode: absolute difference / ratio
JYoYCalculator.calculateChainRatio(data, (current, previous) -> current - previous);
JYoYCalculator.calculateYearOverYearRatio(data, (current, previous) -> current / previous);

// interface mode: default value + formula
JYoYCalculator.calculateChainRatio(data, item -> 0.0, (current, previous) -> current - previous);

// field reference mode: full granularity form
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        sale -> JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        (current, previous) -> current - previous);

// fixed-granularity and auto-detect overloads also accept a formula
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount,
        JTimeGranularity.MONTHLY, Sale::setGrowthRate,
        (current, previous) -> current - previous);
JYoYCalculator.calculateChainRatio(
        sales, Sale::getMonth, Sale::getAmount, Sale::setGrowthRate,
        (current, previous) -> current - previous);

// declarative pipeline
Function<List<MonthlyData>, List<MonthlyData>> fn =
        JYoYCalculator.calculateChainRatioFn((current, previous) -> current - previous);
```

> Argument order is fixed: `defaultFunction` first, then `formula`. Either can be passed alone or together.

> One dataset may mix granularities; calculation is grouped by granularity internally. `DAILY` / `WEEKLY` / `MONTHLY` / `QUARTERLY` / `YEARLY` are all supported.

### 9.11 JQuickRow Temporal Types and Generic Conversion

`JQuickRow` adds convenience readers for `LocalDate`, `LocalTime`, `LocalDateTime`, `ZonedDateTime`, and `Instant`. Each type has four forms: direct read, default value, custom pattern, and custom converter. `JValueConvertFunction<T>` is a generic functional conversion interface, not limited to temporal types; the basic getters support it as well.

#### Temporal Convenience Methods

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

Values may be stored as `java.time` objects, `Date`/`Calendar`, `Instant`, ISO strings, or common `java.sql` date/time types. Failed parsing returns `null`, or the supplied default value when present.

#### Generic Functional Conversion

```java
JValueConvertFunction<Integer> toInt = value -> Integer.parseInt(value.toString());

Integer age = row.getObject("age", toInt);
String ageText = row.getString("age", value -> value.toString(), "N/A");
Long id = row.getLong("id", value -> Long.valueOf(value.toString()), 0L);
Boolean active = row.getBoolean("active", value -> "1".equals(value.toString()), Boolean.FALSE);
Date created = row.getDate("createdAt", value -> Date.from(
        LocalDateTime.parse(value.toString())
                .atZone(ZoneId.systemDefault()).toInstant()));

// generic getAs entry point for any target type
User user = row.getAs("user", value -> User.from(value.toString()));
```

`getObject`, `getString`, `getInt`, `getLong`, `getDouble`, `getBoolean`, and `getDate` all provide `(column, converter)` and `(column, converter, defaultValue)` overloads. When the column is null, the converter returns null, or the converter throws, the result is `null` or the supplied default value.

# **Generating Power with Love (and Caffeine) ☕**

Thank you for using this open-source project! It is completely free and will be maintained continuously, but the
developers do need your support.

---

## **How You Can Help**

1. **Buy Me a Coffee**  
   If this project has saved you time or money, please consider supporting me with a small donation.

2. **Where Your Donation Goes**

- Server costs to keep the project running.
- Feature development to add more value.
- Documentation optimization for a better user experience.

3. **Every Cent Counts**  
   Even a donation of just 1 cent motivates me to debug late into the night!

## **Why Donate?**

✔️ Keep the project **free and ad-free** forever.  
✔️ Support timely responses to issues and community inquiries.  
✔️ Enable planned features for the future.

Thank you for being a partner in making the open-source world better!

--- 

### **Additional Notes**

- The project is maintained with love and caffeine.
- Your support ensures its sustainability and growth.

---

## **🌟 Support Now**

Feel free to leave a message via [email](mailto:goudingcheng@gmail.com) when sponsoring. Your name will be included in
the **"Special Thanks"** list in the project's README file!
![OCBC Pay Now](./pay/paynow.jpg)
![Touch n Go ](./pay/tngGo.jpg)
---