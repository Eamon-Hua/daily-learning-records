# Java 序列化与 RPC 基础

记于 2026.12.29

## Java 原生序列化

- 类实现 `Serializable` 标记接口后可用 `ObjectOutputStream.writeObject` / `ObjectInputStream.readObject` 持久化或传输对象图（含引用关系与对象类型信息）。
- `serialVersionUID` 用于校验序列化与反序列化两端类版本；显式声明固定值可避免类 minor 改动导致 InvalidClassException，字段增删需保证语义兼容。
- `transient` 字段不参与默认序列化，反序列化后为类型零值；敏感字段（密码、令牌）应标记 transient。
- 自定义 `writeObject` / `readObject` 可控制字段序列化逻辑；`writeReplace` / `readResolve` 可替换序列化代理对象（枚举与单例反序列化保护）。
- `Externalizable` 继承 Serializable，由 `writeExternal` / `readExternal` 完全控制内容与构造器调用。
- 反序列化风险：不可信数据流可构造恶意对象链，Java 9+ 用 `ObjectInputFilter` 配置白名单限制允许反序列化的类。

## 序列化协议对比

| 协议 | 特点 | 适用 |
|---|---|---|
| JDK 原生 Serializable | 语言内嵌、保留对象图，体积大、跨语言差、有安全风险 | Java 进程间临时传输、本地持久化 |
| JSON | 文本可读、跨语言、无模式约束 | HTTP REST 接口、配置文件 |
| Protobuf | 二进制、schema 驱动、体积小、编解码快、支持字段兼容演进 | 高性能 RPC、跨语言服务 |
| Hessian / Kryo | 二进制、Java 对象友好、Kryo 性能高但需注册类 | 内部 Java RPC、缓存序列化 |

- 模式演进：Protobuf 保留字段号、不复用已删除字段号、新增字段设默认值，保证前后向兼容。

## RPC 调用链路

1. 客户端代理把方法调用封装为请求对象（接口名、方法名、参数类型与值、请求 ID、超时与追踪上下文）。
2. 按协议序列化为字节流，经网络传输（HTTP/2 或 TCP 长连接）；处理粘包拆包（长度字段或帧协议）与心跳保活。
3. 服务端解码后通过反射或生成代码定位实现类并调用，把结果或异常序列化回写。
4. 客户端按请求 ID 匹配响应，唤醒等待线程；超时未返回则触发重试或降级。

- 重试必须配合幂等键，避免业务重复执行；客户端与服务端需约定超时层级与熔断策略。
- 服务发现、负载均衡、连接池、限流与链路追踪是 RPC 框架的通用配套能力。
