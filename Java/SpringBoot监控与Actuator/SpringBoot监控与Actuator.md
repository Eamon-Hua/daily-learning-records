# Java SpringBoot：Actuator 端点、健康指标与运行监控

记于 2026.12.22

## 依赖与暴露配置

- 引入 `spring-boot-starter-actuator` 后自动注册端点，默认只通过 HTTP 暴露 `health`。
- `management.endpoints.web.exposure.include=health,info,metrics`；生产环境用 `exclude` 精确关闭敏感端点，避免 `*` 全量暴露。
- `management.endpoint.health.show-details=when_authorized` 控制健康详情是否可见；`management.endpoints.web.base-path=/actuator` 可改前缀。
- `management.server.port` 可将管理端口与业务端口分离，再配合防火墙限制来源 IP。

## 常用端点

| 端点 | 用途 |
|---|---|
| /actuator/health | 聚合 HealthIndicator，输出 UP/DOWN/OUT_OF_SERVICE/UNKNOWN |
| /actuator/info | 构建信息、Git 提交、自定义 info.* |
| /actuator/metrics | Micrometer 指标列表与按名称查询（如 jvm.memory.used、http.server.requests） |
| /actuator/beans | Bean 清单、依赖与作用域 |
| /actuator/mappings | Spring MVC 请求映射表 |
| /actuator/threaddump / heapdump | 线程快照与堆转储，用于线上排查 |
| /actuator/loggers | 运行时查看与动态修改日志级别 |
| /actuator/shutdown | 优雅停机（默认关闭） |

## 自定义健康检查与指标

- 实现 `HealthIndicator` 或用 `HealthContributor` 组合，返回 `Health.up().withDetail(...).build()` / `Health.down().withException(e).build()`。
- `management.endpoint.health.probes.enabled=true` 区分 liveness（存活）与 readiness（就绪），容器探针分别指向 `/actuator/health/liveness` 与 `/actuator/health/readiness`。
- Micrometer 提供 Counter、Timer、Gauge、DistributionSummary；通过 `MeterRegistry` 注入使用，可对接 Prometheus 导出端点 `/actuator/prometheus`。
- 自定义端点用 `@Endpoint(id = "xxx")` + `@ReadOperation` / `@WriteOperation` / `@DeleteOperation`（JMX 与 Web 同时支持）。

## 排查与优雅停机

- 接口耗时异常：查 `http.server.requests` 的 count/sum/max、`/actuator/threaddump` 看是否存在 BLOCKED 线程与锁等待。
- 内存增长：查 `jvm.memory.used`、`jvm.gc.pause`，必要时用 `/actuator/heapdump` 导出快照离线分析。
- 配置生效顺序：用 `/actuator/configprops` 与 `/actuator/env` 查看属性值来源。
- `server.shutdown=graceful` + `spring.lifecycle.timeout-per-shutdown-phase` 让容器在停机前处理完在途请求，配合 K8s preStop。
