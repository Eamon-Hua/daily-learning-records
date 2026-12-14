# Java Spring 入门：IOC 容器、依赖注入与 Bean 生命周期

记于 2026.12.11

Spring 的核心是 IOC（控制反转）容器：对象的创建和依赖关系交给容器管理，程序不再 new 对象，而是从容器取。DI（依赖注入）是 IOC 的具体实现方式。

## IOC 与 DI

- **IOC（Inversion of Control）**：把对象的创建、装配、生命周期交给容器控制，反转了"谁来创建对象"的方向。
- **DI（Dependency Injection）**：容器在创建对象时，把它依赖的其他对象注入进来。三种方式：构造器注入、setter 注入、字段注入（@Autowired）。

不用 IOC：

```java
UserService service = new UserService(new UserDao());   // 自己 new，耦合
```

用 IOC：

```java
@Service
public class UserService {
    @Autowired private UserDao userDao;    // 容器注入
}
```

好处：解耦（换实现只改配置/注解）、便于测试（注入 mock）、统一管理对象。

## Bean 与容器

- **Bean**：被 Spring 容器管理的对象。
- **BeanFactory**：IOC 容器顶层接口，懒加载（用到才创建）。
- **ApplicationContext**：BeanFactory 的子接口，功能更全，启动时就创建单例 Bean（除了懒加载的），实际开发用这个。

注册 Bean 的方式：
- `@Component` / `@Controller` / `@Service` / `@Repository` 标注类 + 组件扫描 `@ComponentScan`
- `@Bean` 写在配置类方法上，方法返回值作为 Bean
- XML `<bean>`（老方式）

## 依赖注入细节

```java
@Service
public class OrderService {
    private final UserDao userDao;
    // 构造器注入（推荐：依赖不可变、不为 null、便于测试）
    public OrderService(UserDao userDao) { this.userDao = userDao; }
}
```

- `@Autowired` 默认按类型（byType）装配；同类型多个 Bean 时按名称（byName，用字段名匹配）或 `@Qualifier("beanName")` 指定。
- `@Primary` 标记首选 Bean。
- `@Resource`（JSR-250）默认按名称装配。
- 循环依赖：Spring 用三级缓存解决单例 setter/字段注入的循环依赖；构造器循环依赖无法解决。

## Bean 作用域

- **singleton**（默认）：容器中一个 Bean 只有一个实例。
- **prototype**：每次获取都新建实例。
- request / session / application：Web 环境作用域。

## Bean 生命周期

1. 实例化（调用构造器）
2. 属性赋值（注入依赖）
3. 初始化：
   - `BeanNameAware` / `BeanFactoryAware` 等 Aware 回调
   - `BeanPostProcessor.postProcessBeforeInitialization()`
   - `@PostConstruct` / `InitializingBean.afterPropertiesSet()` / 自定义 init-method
   - `BeanPostProcessor.postProcessAfterInitialization()`（AOP 代理就在这里生成）
4. 使用
5. 销毁：`@PreDestroy` / `DisposableBean.destroy()` / destroy-method

记忆口诀：实例化 → 注入 → 初始化 → 使用 → 销毁。

## Spring 模块

- spring-core / spring-beans：IOC 基础
- spring-context：ApplicationContext、事件、国际化
- spring-aop：面向切面编程
- spring-jdbc / spring-tx：数据库与事务
- spring-webmvc：Web 层（SpringMVC）

SpringBoot 在 Spring 基础上加了自动配置、starter 依赖、内嵌容器，开箱即用。

配套代码用一个无第三方依赖的迷你 IOC 容器，演示"扫描注解 → 创建 Bean → 按类型/字段注入 → 生命周期回调"的核心原理。
