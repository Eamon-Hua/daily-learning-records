# Java 项目实战：SSM 整合、分层架构设计与接口联调

记于 2026.12.17

## SSM 组成与职责

- **Spring**：IOC 容器与事务管理，整合持久层与 Web 层，管理 Bean 生命周期与依赖注入。
- **Spring MVC**：Web 层，DispatcherServlet 分发请求、参数绑定、视图/消息转换与异常处理。
- **MyBatis**：持久层，Mapper 接口 + XML 映射 SQL，SqlSessionFactory 由 Spring 托管。

整合核心：让 Spring 容器持有 SqlSessionFactory 与 SqlSessionTemplate，Mapper 接口通过 `MapperFactoryBean` / `@MapperScan` 注册为容器 Bean，Service 的 `@Transactional` 与 SqlSession 绑定到同一 DataSource 与事务管理器 `DataSourceTransactionManager`。

## 整合配置要点

```xml
<!-- Spring 与 MyBatis 整合 -->
<bean id="dataSource" class="com.alibaba.druid.pool.DruidDataSource">
  <property name="url" value="${jdbc.url}"/>
  <property name="username" value="${jdbc.username}"/>
  <property name="password" value="${jdbc.password}"/>
</bean>
<bean id="sqlSessionFactory" class="org.mybatis.spring.SqlSessionFactoryBean">
  <property name="dataSource" ref="dataSource"/>
  <property name="mapperLocations" value="classpath:mapper/*.xml"/>
  <property name="typeAliasesPackage" value="com.example.entity"/>
</bean>
<bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">
  <property name="basePackage" value="com.example.mapper"/>
</bean>
<bean id="transactionManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
  <property name="dataSource" ref="dataSource"/>
</bean>
<tx:annotation-driven transaction-manager="transactionManager"/>
```

- 传统 SSM 用 `web.xml` 配置 `ContextLoaderListener`（根容器，Service/Mapper）与 `DispatcherServlet`（Web 容器，Controller），两容器父子关系：子容器可访问父容器 Bean，反之不行。
- Spring Boot 中由 `mybatis-spring-boot-starter` 自动完成上述装配，不再需要手写 XML。

## 分层架构

```
Controller (接收请求/校验/返回 Result)
    ↓
Service (业务逻辑/事务边界)  ← 可选 ServiceImpl
    ↓
Mapper (SQL 访问)
    ↓
MySQL
```

- 依赖方向单向向下，禁止 Controller 直接调 Mapper、Mapper 反向依赖 Service。
- 实体分层：Entity 对应表结构；DTO 承载写请求参数；VO 承载响应；Query 对象承载查询条件。
- 跨层转换用 BeanUtils / MapStruct，不把 Entity 直接暴露到接口响应。
- Service 层是事务边界：`@Transactional` 加在 Service 实现类方法上，不在 Controller 或 Mapper 上。
- 事务传播：默认 `REQUIRED`；同一 Service 内部自调用不经过代理，事务注解不会生效（需拆到另一个 Bean 或自注入代理对象）。

## 接口联调

- 后端自测：Postman / Apifox / curl 按接口文档逐条验证正常、参数缺失、越权与异常场景。
- MockMvc 不启端口直接测 Controller → Service → Mapper（可注入 H2 或测试库）。
- 前后端联调：约定统一返回体、错误码、分页格式、时间格式与鉴权头；用 Swagger/Knife4j 生成接口文档。
- 跨域：`@CrossOrigin` 或 Spring MVC `CorsFilter`/`CorsConfigurationSource` 配置允许的源、方法、请求头。
- 常见联调问题与定位：
  - 404：路径或 context-path 不匹配、Controller 未被扫描。
  - 400：参数名/类型不匹配、JSON 字段名与 DTO 不一致、校验失败。
  - 415：请求 Content-Type 与 `@RequestBody` 不匹配。
  - 500：看服务端异常栈，高频为 `Invalid bound statement`、`NullPointerException`、SQL 语法或连接异常。
  - 事务未回滚：异常被 catch 吞掉、抛受检异常未配 `rollbackFor`、自调用绕过代理。
