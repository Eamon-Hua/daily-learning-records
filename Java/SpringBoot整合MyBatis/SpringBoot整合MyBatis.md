# Java SpringBoot：整合 MyBatis、REST 接口开发与测试

记于 2026.12.16

## 整合依赖与配置

```xml
<dependency>
  <groupId>org.mybatis.spring.boot</groupId>
  <artifactId>mybatis-spring-boot-starter</artifactId>
  <version>3.0.4</version>
</dependency>
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>runtime</scope>
</dependency>
```

`mybatis-spring-boot-starter` 引入 MyBatis、mybatis-spring 与 JDBC Starter，触发 `MybatisAutoConfiguration`：按 DataSource 构造 `SqlSessionFactory`，注册 `SqlSessionTemplate`，并扫描 Mapper 接口注册为 Bean。

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/lis_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
mybatis:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.example.entity
  configuration:
    map-underscore-to-camel-case: true
    default-statement-timeout: 30
```

- 启动类加 `@MapperScan("com.example.mapper")`，或每个接口加 `@Mapper`。
- 事务用 `@Transactional`（来自 Spring），由 `DataSourceTransactionManager` 管理，异常默认回滚 RuntimeException 与 Error；`rollbackFor = Exception.class` 可覆盖受检异常。
- 分页用 PageHelper 或 MyBatis-Plus 分页插件，底层改写 SQL 加 `LIMIT`。

## 分层结构

- Controller：接收请求、参数校验、调用 Service、返回统一 Result。
- Service：业务逻辑与事务边界，接口与实现分离。
- Mapper/DAO：SQL 访问，接口 + XML。
- Entity / DTO / VO：实体、入参、出参对象分离。

## REST 接口开发示例

```java
@RestController
@RequestMapping("/api/v1/depts")
@RequiredArgsConstructor
public class DeptController {
    private final DeptService deptService;

    @GetMapping("/{id}")
    public Result<DeptVO> get(@PathVariable Long id) {
        return Result.ok(deptService.getById(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody DeptCreateDTO dto) {
        return Result.created(deptService.create(dto));
    }
}

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {
    private final DeptMapper deptMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DeptCreateDTO dto) {
        Dept dept = new Dept();
        dept.setName(dto.getName());
        deptMapper.insert(dept);
        return dept.getId();
    }
}
```

- 构造注入配合 `final` 字段与 `@RequiredArgsConstructor`，避免字段注入的循环依赖隐性化与测试不便。
- 统一返回体 `{code, message, data, timestamp}`；`@RestControllerAdvice` 捕获参数校验、业务与系统异常并转成对应 HTTP 状态码。

## 测试方式

- **单元测试**：`@SpringBootTest` 启动完整上下文，或 `@MybatisTest` 只加载 MyBatis 组件（配合 H2 内存库），用 `@Transactional` 让测试数据自动回滚。
- **Mapper 测试**：`@SpringBootTest` + `@AutoConfigureMockMvc` 测接口；直接注入 Mapper 测 SQL 映射与动态条件。
- **接口测试**：MockMvc 模拟 HTTP 请求，校验状态码与 JSON 响应：

```java
@SpringBootTest
@AutoConfigureMockMvc
class DeptControllerTest {
    @Autowired MockMvc mockMvc;

    @Test
    void getNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/depts/999"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.code").value(404));
    }
}
```

- 集成测试用 Testcontainers 起真实 MySQL 容器，保证 SQL 方言与生产一致；测试数据用 `@Sql` 脚本准备。
- 常见报错：`Invalid bound statement (not found)` 表示 Mapper 方法与 XML id 不匹配或 XML 未被扫描；`No qualifying bean of type DataSource` 表示缺少数据源配置或驱动依赖。
