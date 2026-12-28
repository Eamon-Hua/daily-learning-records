# Java Spring MVC：参数绑定、JSON 交互与 RESTful 接口设计

记于 2026.12.14

## 参数绑定

Spring MVC 通过 `HandlerMethodArgumentResolver` 把请求数据转成方法参数：

- `@PathVariable`：取路径变量，`/user/{id}` → `@PathVariable Long id`。
- `@RequestParam`：取 query 参数或表单字段，支持 `required`、`defaultValue`。
- `@RequestBody`：读取请求体，由 `HttpMessageConverter` 反序列化为对象（JSON → Java）。
- `@RequestHeader`：取请求头；`@CookieValue` 取 Cookie。
- 普通 POJO：按属性名自动绑定 query/表单参数，支持级联属性 `address.city`。
- `HttpServletRequest` / `HttpServletResponse` / `HttpSession`：容器直接注入。
- 类型 converters：内置字符串转基本类型、日期（`@DateTimeFormat`）、枚举；自定义实现 `Converter<S,T>` 并注册到 `FormattingConversionService`。
- 校验：`@Valid` + JSR-380 注解（`@NotNull`、`@Size`、`@Pattern`），错误存入 `BindingResult`，不声明则抛 `MethodArgumentNotValidException`。

## JSON 交互

- Spring Boot 默认使用 Jackson：`MappingJackson2HttpMessageConverter`。
- 请求：`Content-Type: application/json`，`@RequestBody` 把 JSON 反序列化为 DTO。
- 响应：控制器返回对象 + `@ResponseBody`（或 `@RestController`），序列化为 JSON。
- Jackson 注解：`@JsonProperty` 改字段名、`@JsonIgnore` 忽略、`@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")` 格式化日期、`@JsonInclude(NON_NULL)` 忽略 null。
- 全局日期格式：`spring.jackson.date-format` 与 `spring.jackson.time-zone=GMT+8`。
- 反序列化未知字段默认报错（`FAIL_ON_UNKNOWN_PROPERTIES`），可在配置中关闭。
- 文件上传：`MultipartFile`，`spring.servlet.multipart.max-file-size` 限制单文件大小。

## RESTful 设计

- 资源用名词复数表示：`/users`、`/orders/{id}`，不用动词。
- HTTP 方法表达操作：GET 查询（安全幂等）、POST 新增（非幂等）、PUT 全量更新（幂等）、PATCH 局部更新、DELETE 删除（幂等）。
- 状态码：200 成功、201 创建成功（返回 Location）、204 无响应体、400 参数错误、401 未认证、403 无权限、404 不存在、409 冲突、500 服务端错误。
- 版本控制：路径版本 `/api/v1/users` 或 Accept 头版本。
- 查询参数：分页 `page`/`size`、排序 `sort=createTime,desc`、过滤 `?dept=技术部&status=1`。
- 响应体统一结构：code、message、data、timestamp；错误响应带错误码与描述。

## 统一返回与异常处理

```java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @GetMapping("/{id}")
    public Result<UserVO> get(@PathVariable Long id) { ... }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody UserCreateDTO dto) { ... }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserUpdateDTO dto) { ... }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { ... }
}

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> onValid(MethodArgumentNotValidException e) { ... }
}
```

- DTO 分层：请求 DTO、响应 VO 与实体 Entity 分离，避免暴露敏感字段和直接绑定实体。
- 幂等性：POST 重复提交可要求客户端带唯一业务键或幂等 Token，服务端做去重。
