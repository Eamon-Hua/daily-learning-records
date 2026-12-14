# Java Spring AOP：切面、通知与切点表达式

记于 2026.12.11

AOP（面向切面编程）把横切关注点（日志、事务、权限、性能统计）从业务逻辑中抽出来，统一织入，避免每个方法都写重复代码。Spring AOP 基于动态代理实现。

## 核心概念

- **切面（Aspect）**：横切逻辑的模块，包含通知和切点（一个类）。
- **通知（Advice）**：切面要做的具体事情，以及什么时候做。
- **切点（Pointcut）**：匹配哪些方法要被增强的规则（切点表达式）。
- **连接点（JoinPoint）**：程序执行中可被织入的点，Spring AOP 里就是方法调用。
- **织入（Weaving）**：把通知应用到目标方法生成代理的过程。
- **目标对象（Target）**：被增强的原对象。
- **代理对象（Proxy）**：织入增强后的对象，调用方实际拿到的是它。

## 五种通知类型

| 注解 | 时机 |
|---|---|
| `@Before` | 目标方法执行前 |
| `@After` | 目标方法执行后（无论是否异常，finally） |
| `@AfterReturning` | 成功返回后（异常时不执行） |
| `@AfterThrowing` | 抛异常后 |
| `@Around` | 环绕，可控制方法是否执行、改返回值、吞异常，最强大 |

```java
@Aspect
@Component
public class LogAspect {
    // 切点：com.example.service 包下所有类的所有方法
    @Pointcut("execution(* com.example.service.*.*(..))")
    public void servicePointcut() {}

    @Before("servicePointcut()")
    public void before(JoinPoint jp) {
        System.out.println("前置: " + jp.getSignature().getName());
    }

    @Around("servicePointcut()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();          // 调用目标方法，不写这行目标方法不执行
        } finally {
            System.out.println("耗时: " + (System.currentTimeMillis()-start) + "ms");
        }
    }
}
```

`@Around` 必须调用 `pjp.proceed()` 才会执行目标方法，否则目标方法被拦截不执行。

## 切点表达式

`execution(修饰符 返回类型 包.类.方法(参数) 异常)`，最常用的是：

```
execution(* com.example.service.*.*(..))
         ↑ 返回类型  包.类.方法  任意参数
```

- `*`：通配任意（一个段）。
- `..`：包下所有层级 / 任意多个参数。
- 例：`execution(* *.Service+.*(..))` 匹配所有 Service 接口及实现类的方法。

其他指示器：
- `within(com.example..*)`：匹配包下所有类的方法。
- `args(java.lang.String)`：匹配参数类型。
- `@annotation(anno)`：匹配标注了指定注解的方法（如自定义 `@Log`）。
- `@target` / `@within`：按类上的注解匹配。
- 组合：`&&`（与）、`||`（或）、`!`（非）。

## 实现原理

Spring AOP 用动态代理：
- 目标类实现接口 → JDK 动态代理（`Proxy` + `InvocationHandler`）
- 目标类无接口 → CGLIB 生成子类
- Bean 在生命周期的 `postProcessAfterInitialization` 阶段被包装成代理对象（见 Spring入门、反射与动态代理）

注意：
- 同一个类内部方法 A 调用方法 B，B 上的切面**不会生效**（因为没经过代理对象，this 调用绕过了代理）。要生效需通过代理对象调用或 AspectJ 织入。
- final 类/方法、private 方法无法被代理增强。
- Spring AOP 只拦截方法，不能拦截字段、构造器（AspectJ 可以）。

## 典型应用

- `@Transactional` 声明式事务：方法执行前开事务，成功提交、异常回滚——就是 Around 通知。
- 操作日志、权限校验、接口耗时统计、缓存（查缓存→没有则执行方法→写缓存）。

配套代码用 JDK 动态代理模拟一个"方法前后加日志 + 耗时统计"的切面，演示 AOP 的织入原理（无第三方依赖）。
