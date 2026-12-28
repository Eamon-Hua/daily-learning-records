# Java Spring MVC：请求流程、DispatcherServlet 与 @RequestMapping

记于 2026.12.14

## 核心组件

- **DispatcherServlet**：前端控制器，所有 HTTP 请求先进入它，统一调度后续组件。
- **HandlerMapping**：根据请求路径、方法找到对应的 Handler（Controller 方法）及拦截器链。
- **HandlerAdapter**：调用 Handler，屏蔽不同 Handler 类型的调用差异（如@RequestMapping 方法、Controller 接口）。
- **HandlerInterceptor**：请求处理前后的拦截，作用于 Handler 级别。
- **ModelAndView**：Handler 返回的模型数据与视图名（现代 REST 常直接返回对象，由消息转换器序列化）。
- **ViewResolver**：把逻辑视图名解析为具体 View（InternalResourceViewResolver 拼接前后缀）。
- **HandlerExceptionResolver**：处理流程中抛出的异常，转成错误视图或错误响应。

## 完整请求流程

1. 请求到达 Tomcat，经 web.xml 或 Spring Boot 自动注册的 `DispatcherServlet` 拦截。
2. `DispatcherServlet` 遍历 `HandlerMapping`，匹配到 Handler 与拦截器链。
3. 执行拦截器的 `preHandle`；返回 false 则直接结束，不再调用 Handler。
4. 通过 `HandlerAdapter` 调用 Controller 方法，期间完成参数绑定、类型转换、数据校验。
5. Handler 执行完毕，执行拦截器 `postHandle`。
6. 若返回 ModelAndView，由 `ViewResolver` 解析视图并渲染；若标记 `@ResponseBody`，由 `HttpMessageConverter` 把返回值写入响应体。
7. 执行拦截器 `afterCompletion`（无论成功或异常都会执行）。
8. 任意步骤抛异常，交给 `HandlerExceptionResolver`（`@ControllerAdvice` + `@ExceptionHandler`）处理。

## @RequestMapping 映射规则

- 可标注在类和方法上，类路径与方法路径拼接：`@RequestMapping("/user")` + `@RequestMapping("/list")` → `/user/list`。
- 属性：`value`/`path`（路径，支持 `{id}` 路径变量与 `*` `**` 通配）、`method`（限制 HTTP 方法）、`params`（要求请求参数存在或相等）、`headers`、`consumes`（请求 Content-Type）、`produces`（响应 Content-Type）。
- 组合注解：`@GetMapping` = `@RequestMapping(method=GET)`，另有 `@PostMapping`、`@PutMapping`、`@DeleteMapping`、`@PatchMapping`。
- 多路径匹配时按精确度排序：字面路径 > 通配符路径 > `{变量}` 路径 > `**`。

## 拦截器与过滤器区别

- **Filter**（Servlet 规范）：在 DispatcherServlet 之前，作用于所有请求（含静态资源），可改请求/响应体。
- **Interceptor**（Spring MVC）：在 DispatcherServlet 内部，只拦截进入 Handler 的请求，能拿到 Handler 方法信息，常用于鉴权、日志、耗时统计。
- 执行顺序：Filter.pre → DispatcherServlet → Interceptor.preHandle → Handler → postHandle → 视图渲染 → afterCompletion → Filter.post。

## DispatcherServlet 初始化

- 继承 `FrameworkServlet` → `HttpServletBean` → `HttpServlet`，`doService` 最终调用 `doDispatch`。
- Spring Boot 通过 `DispatcherServletAutoConfiguration` 注册，默认映射 `/`，静态资源由 `ResourceHttpRequestHandler` 处理。
- `doDispatch` 主线：getHandler → getHandlerAdapter → preHandle → handle → postHandle → processDispatchResult → afterCompletion。
