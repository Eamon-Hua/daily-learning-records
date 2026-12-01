# Java Optional 类

记于 2026.11.30

Optional 是 java.util 包的容器类，一个非空不可变的引用 holder，用来表达"值可能不存在"。JDK8 引入，典型场景是方法返回值：调用方拿到 Optional 就必须显式处理空的情况。

## 创建方式

```java
Optional<String> o1 = Optional.of("abc");       // 值不能为 null，传 null 抛 NullPointerException
Optional<String> o2 = Optional.ofNullable(maybeNull()); // 可能为 null，为 null 得到 empty
Optional<String> o3 = Optional.empty();          // 空 Optional
```

of 和 ofNullable 的分工：确定不为 null 用 of，把 null 传给 of 属于编程错误，让 NPE 尽早暴露；值来源不确定用 ofNullable。

## 取值方法

| 方法 | 行为 |
| :--- | :--- |
| `get()` | 值存在返回值，不存在抛 NoSuchElementException，不建议直接用 |
| `orElse(默认值)` | 空则返回默认值，**参数无论空不空都先求值** |
| `orElseGet(Supplier)` | 空时才执行 Supplier 求默认值，开销大的默认值用它 |
| `orElseThrow(Supplier)` | 空时抛指定异常 |
| `orElseThrow()` | JDK10+，空时抛 NoSuchElementException |

orElse 的陷阱：

```java
// 假设 config() 是空 Optional
Optional.empty().orElse(getDefault());       // getDefault() 被执行
Optional.empty().orElseGet(this::getDefault); // 不会被执行
```

## 转换与判断

```java
Optional<String> name = Optional.ofNullable(getName());

name.map(String::toUpperCase)          // 有值才转换，返回 Optional<String>
    .filter(s -> s.length() > 0)       // 不满足条件变 empty
    .orElse("无名");

name.isPresent();  // 是否有值，boolean
name.isEmpty();    // JDK11+，是否为空
name.ifPresent(v -> System.out.println(v));       // 有值才执行 Consumer
name.ifPresentOrElse(v -> use(v), () -> fallback()); // JDK9+，有值走左边，空走右边
```

map 对 null 返回值自动包成 empty，不会 NPE。多层链式调用替代嵌套 null 判断：

```java
// 传统写法
String city = null;
if (user != null && user.getAddress() != null) {
    city = user.getAddress().getCity();
}

// Optional 写法
String city = Optional.ofNullable(user)
    .map(User::getAddress)
    .map(Address::getCity)
    .orElse("未知");
```

## 使用边界

- Optional 设计为**返回值**类型，不要用作字段类型、方法参数或集合元素
- 不要用 `o.get()` 后直接用，等于没处理空；先 orElse/ifPresent 链式收尾
- Optional 本身可为 null 的变量没有意义，Optional 字段返回时保证返回 empty 而非 null
- 基本类型对应 OptionalInt、OptionalLong、OptionalDouble，避免装箱

## 与集合返回值

返回集合时优先返回空集合而不是 Optional：`List.of()` / `Collections.emptyList()`，调用方遍历空集合自然什么都不做，比 Optional 包装少一层。
