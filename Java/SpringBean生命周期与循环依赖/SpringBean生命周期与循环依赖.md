# Java Spring：Bean 生命周期与三级缓存解决循环依赖

记于 2026.12.21

## Bean 生命周期

单例 Bean 在容器刷新阶段完成实例化，主要节点顺序：

1. `InstantiationAwareBeanPostProcessor.postProcessBeforeInstantiation`：可返回代理对象短路后续流程。
2. 构造器实例化（推断构造方法）。
3. `populateBean`：属性填充与依赖注入，按名称/类型解析依赖 Bean。
4. `Aware` 回调：`BeanNameAware`、`BeanFactoryAware`、`ApplicationContextAware`、`EnvironmentAware`。
5. `BeanPostProcessor.postProcessBeforeInitialization`。
6. 初始化：`@PostConstruct` -> `InitializingBean.afterPropertiesSet` -> 自定义 `init-method`。
7. `BeanPostProcessor.postProcessAfterInitialization`（AOP 代理在此生成）。
8. 容器关闭：`@PreDestroy` -> `DisposableBean.destroy` -> 自定义 `destroy-method`。

## 三级缓存

`DefaultSingletonBeanRegistry` 维护三个 Map：

| 缓存 | 字段 | 存放内容 |
|---|---|---|
| 一级 | singletonObjects | 完整可用的单例 Bean |
| 二级 | earlySingletonObjects | 提前暴露的原始 Bean 或早期代理 |
| 三级 | singletonFactories | ObjectFactory，用于按需生成早期引用 |

- 创建 A 时，实例化后先把 `() -> getEarlyBeanReference(beanName, mbd, bean)` 放入三级缓存，再填充属性。
- 填充 A 的依赖 B 时触发创建 B；B 依赖 A，依次查一级、二级、三级，命中三级则调用工厂得到 A 的早期引用并升级到二级。
- B 完成后回到 A，A 完成初始化与 AOP 代理后放入一级，并清除二、三级缓存。
- 若 B 在拿到早期引用时 A 最终又被其他后置处理器生成了不同代理，则通过 `earlySingletonExposure` 与 ObjectFactory 保证提前引用与最终对象一致。

## 为什么必须使用三级缓存

- 只用两级缓存直接存原始对象，遇到 AOP 时 B 注入的是未代理的原始 A，与容器中最终的代理 A 不一致。
- 三级缓存存放工厂而非对象本身：只有发生循环依赖时才提前创建代理，没有循环依赖则在 `postProcessAfterInitialization` 正常生成代理，避免所有 Bean 过早代理。

## 无法解决的循环依赖

- 构造器注入循环依赖：A 的构造需要 B、B 的构造需要 A，实例化阶段无法提前暴露 ObjectFactory，抛 `BeanCurrentlyInCreationException`。
- 原型（prototype）作用域循环依赖：原型 Bean 不进单例缓存，每次创建新实例导致无限递归。
- `@Async` / `@Transactional` 与循环依赖叠加时可能出现代理不一致，可用 `@Lazy` 在注入点延迟解析打破创建链。
- 解决方案：改用 setter/字段注入、在注入点加 `@Lazy`、或用 `ObjectProvider` 延迟获取。
