# Java JUnit 单元测试

记于 2026.12.03

JUnit 是 Java 最常用的单元测试框架。JUnit5（Jupiter）由三部分组成：JUnit Platform（测试引擎运行平台）、JUnit Jupiter（新编程模型）、JUnit Vintage（兼容 JUnit4）。

## 依赖配置

Maven（JUnit5）：

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
</dependency>
<!-- maven-surefire-plugin 3.x 才能跑 Jupiter -->
```

## 常用注解

```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    @BeforeAll    static void 全局准备() { System.out.println("所有测试前一次"); }
    @BeforeEach   void 每个测试前() { System.out.println("每个测试前执行"); }

    @Test void 加法() {
        assertEquals(5, new Calculator().add(2, 3));
    }

    @Test @DisplayName("除法要处理除数为零")
    void 除法() {
        assertThrows(ArithmeticException.class, () -> new Calculator().divide(1, 0));
    }

    @Test @Disabled("暂不执行")
    void 暂时跳过() {}

    @AfterEach   void 每个测试后() { System.out.println("每个测试后执行"); }
    @AfterAll    static void 全局清理() { System.out.println("所有测试后一次"); }
}
```

| 注解 | 执行时机 |
| :--- | :--- |
| @Test | 标记测试方法 |
| @BeforeEach | 每个测试方法前执行 |
| @AfterEach | 每个测试方法后执行 |
| @BeforeAll | 所有测试前执行一次（静态方法） |
| @AfterAll | 所有测试后执行一次（静态方法） |
| @DisplayName | 自定义测试显示名称 |
| @Disabled | 禁用测试 |
| @ParameterizedTest | 参数化测试，配合 @ValueSource 等 |
| @Nested | 嵌套测试类 |

@BeforeEach 用来初始化每个测试共用的对象，保证测试之间互不干扰——每个测试方法拿到的是新对象，测试执行顺序不应影响结果。

## 断言方法

Assertions 类（静态导入）：

```java
assertEquals(期望, 实际);              // 相等
assertNotEquals(a, b);                // 不等
assertTrue(条件);  assertFalse(条件); // 布尔
assertNull(obj);   assertNotNull(obj);
assertSame(a, b);  assertNotSame(a, b); // 引用相同/不同
assertArrayEquals(期望数组, 实际数组);
assertThrows(异常类.class, () -> { ... }); // 断言抛异常，返回异常对象
assertTimeout(Duration.ofSeconds(1), () -> {...}); // 超时
assertAll("分组",                      // 组合断言，全部执行完一起报告
    () -> assertEquals(...),
    () -> assertTrue(...)
);
```

失败时可传第三个参数作为消息：`assertEquals(5, result, "加法结果不对")`。

## 参数化测试

```java
@ParameterizedTest
@ValueSource(ints = {1, 3, 5})
void 奇数判断(int n) { assertTrue(n % 2 == 1); }

@ParameterizedTest
@CsvSource({"1,2,3", "4,5,9"})
void 多参数加法(int a, int b, int expected) {
    assertEquals(expected, a + b);
}
```

## @Test 的运行原理

JUnit 底层就是**注解 + 反射**：

1. 测试引擎扫描 classpath 下带 @Test 的方法
2. 对每个方法：调 @BeforeEach 方法 → 调 @Test 方法 → 调 @AfterEach 方法
3. 捕获断言异常，异常即失败；收集结果输出报告

注解本身不含逻辑，只是标记；真正的调度由测试引擎用反射完成：`method.invoke(测试对象)`。

## 测试规范

- 测试方法名表达清楚测什么，一个方法测一个场景
- 断言写清楚期望值与实际值，不用 System.out.println 代替断言
- 测试不依赖外部状态（数据库、网络、顺序），必要时用 Mockito 打桩
- 首字母小写的测试方法名 + @DisplayName 中文说明，可读性好
