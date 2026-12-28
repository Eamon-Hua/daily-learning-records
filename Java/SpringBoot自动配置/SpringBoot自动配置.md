# Java SpringBoot：自动配置原理、起步依赖与 application.yml

记于 2026.12.16

## 起步依赖（Starter）

- Starter 是一组预聚合的依赖坐标（pom 中只需引一个 `spring-boot-starter-web`，传递引入 Spring MVC、Jackson、Tomcat、Validation 等）。
- 命名规范：官方 `spring-boot-starter-xxx`，第三方 `xxx-spring-boot-starter`。
- Starter 本身通常不含代码，只做依赖传递；自动配置代码在对应的 `xxx-autoconfigure` 模块中。
- 版本由 `spring-boot-starter-parent` 或 `spring-boot-dependencies`（BOM）统一管理，引入依赖不写 version。

## 自动配置原理

入口：`@SpringBootApplication` = `@SpringBootConfiguration` + `@EnableAutoConfiguration` + `@ComponentScan`。

- `@EnableAutoConfiguration` 通过 `@Import(AutoConfigurationImportSelector.class)` 导入配置类。
- `AutoConfigurationImportSelector` 读取 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（Spring Boot 3.x；2.x 为 `META-INF/spring.factories` 中 `EnableAutoConfiguration` 键），加载候选自动配置类。
- 每个自动配置类用条件注解决定是否生效：
  - `@ConditionalOnClass` / `@ConditionalOnMissingClass`：classpath 存在/缺失指定类。
  - `@ConditionalOnBean` / `@ConditionalOnMissingBean`：容器中存在/不存在指定 Bean（用户自定义 Bean 优先，自动配置退让）。
  - `@ConditionalOnProperty`：配置文件中某属性满足指定值。
  - `@ConditionalOnWebApplication`：Web 应用环境。
  - `@ConditionalOnSingleCandidate`：仅有一个候选 Bean。
- 自动配置类常配合 `@EnableConfigurationProperties(XxxProperties.class)` 把 `application.yml` 中的前缀属性绑定到配置对象，再据此构造 Bean。
- 加载顺序用 `@AutoConfiguration(after=..., before=...)` 控制。

## 条件装配示例

```java
@AutoConfiguration
@ConditionalOnClass(RedisTemplate.class)
@EnableConfigurationProperties(RedisProperties.class)
public class RedisAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<Object,Object> redisTemplate(RedisConnectionFactory factory) { ... }
}
```

- 引入 `spring-boot-starter-data-redis` → 类路径有 RedisTemplate → 条件满足 → 若用户未自定义 redisTemplate，则注册默认 Bean。
- 排查自动配置：`--debug` 启动，查看 `CONDITIONS EVALUATION REPORT`，列出每个自动配置类匹配/未匹配的原因。

## application.yml 配置

- YAML 按缩进层级表达，比 properties 更简洁；同名配置项 YAML 与 properties 并存时 properties 优先。
- 支持多文档块 `---` 区分 profile，或拆分 `application-dev.yml`、`application-prod.yml`，用 `spring.profiles.active` 激活。
- 占位符 `${VAR:default}` 读取环境变量/系统属性，支持默认值；敏感信息（密码、密钥）用环境变量或配置中心注入，不入库。
- 配置优先级（高到低）：命令行参数 > 环境变量 > 配置文件（当前 profile > 主配置）> 默认值。
- 自定义配置用 `@ConfigurationProperties(prefix="app")` 或 `@Value("${app.name}")` 绑定，前者支持校验与类型安全，推荐。

```yaml
server:
  port: 8080
spring:
  profiles:
    active: dev
  datasource:
    url: jdbc:mysql://localhost:3306/db_app?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: ${DB_PASSWORD}
mybatis:
  mapper-locations: classpath*:/mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
app:
  name: lis-service
```

## 启动流程概要

1. `SpringApplication.run()` 创建应用上下文，推断 Web 应用类型（Servlet/Reactive/None）。
2. 加载 `ApplicationInitializer` / `ApplicationListener`，准备环境（读取配置与命令行参数）。
3. 创建 BeanFactory，加载主配置类（@ComponentScan 扫描组件）。
4. 刷新上下文：执行自动配置导入、条件评估、Bean 实例化与依赖注入。
5. 若是 Web 应用，启动内嵌 Tomcat/Jetty/Netty，发布 `ApplicationReadyEvent`。
