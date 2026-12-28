# Java MyBatis：结果映射、关联查询与一级二级缓存

记于 2026.12.15

## resultType 与 resultMap

- `resultType`：列名与 POJO 属性名按驼峰自动映射（需开启 `mapUnderscoreToCamelCase: true`），适用于简单单表查询，返回 Map 时列名为 key。
- `resultMap`：显式声明列与属性的映射关系，支持主键 `<id>`、普通列 `<result>`、构造器 `<constructor>`、类型处理器与嵌套映射，是复杂查询的主要方式。

```xml
<resultMap id="UserResult" type="User">
  <id property="id" column="user_id"/>
  <result property="userName" column="user_name"/>
  <result property="deptName" column="dept_name"/>
</resultMap>
<select id="selectUser" resultMap="UserResult">
  SELECT u.id AS user_id, u.name AS user_name, d.name AS dept_name
  FROM t_user u LEFT JOIN t_dept d ON d.id = u.dept_id WHERE u.id = #{id}
</select>
```

- 自动映射级别 `autoMappingBehavior`：NONE / PARTIAL（默认，不自动映射嵌套结果）/ FULL（谨慎使用）。
- `null` 值处理：嵌套映射中若关联列为 NULL，MyBatis 可能不创建嵌套对象，可用 `resultMap` 的 `notNullColumn` 控制。

## 关联查询

- `<association>`：一对一或多对一，如订单对应一个用户。
- `<collection>`：一对多，如用户拥有多个订单。
- 两种加载方式：
  - **嵌套结果映射（JOIN）**：一条 SQL 关联查询出所有列，再用 `<association>`/`<collection>` 按列分组组装，避免 N+1，但多对多会产生笛卡尔积重复列。
  - **嵌套select查询（分步）**：先查主对象，再按外键执行另一条 select，配置简单但可能产生 N+1 查询；开启 `lazyLoadingEnabled` 可延迟到访问属性时再查。

```xml
<!-- 一对多：按 user_id 分组装配 orders -->
<resultMap id="UserWithOrders" type="User">
  <id property="id" column="id"/>
  <result property="name" column="name"/>
  <collection property="orders" ofType="Order">
    <id property="id" column="order_id"/>
    <result property="orderNo" column="order_no"/>
  </collection>
</resultMap>
```

- N+1 解决方案：改用 JOIN 一次查出、批量查询（`WHERE user_id IN (...)`）后按 ID 在内存中分组、开启二级缓存。

## 一级缓存（本地缓存）

- 作用域为 `SqlSession`，默认开启（`localCacheScope=SESSION`）。
- 同一个 SqlSession 内，相同 SQL 与参数的查询第二次直接从内存返回，不再访问数据库。
- 执行 `INSERT`/`UPDATE`/`DELETE`、`commit()`、`rollback()`、`close()` 或调用 `clearCache()` 会清空一级缓存，避免脏读。
- 设置为 `STATEMENT` 时每次查询后清空，相当于关闭跨语句复用。
- Spring 集成下每个事务/请求使用独立 SqlSession，跨请求不共享一级缓存。

## 二级缓存（全局缓存）

- 作用域为 namespace（Mapper 级别），多个 SqlSession 共享，默认关闭。
- 开启步骤：全局 `cacheEnabled=true`；Mapper XML 中加 `<cache eviction="LRU" flushInterval="60000" size="1024" readOnly="false"/>`；实体类实现 `Serializable`。
- 回收策略：`LRU`（默认）、`FIFO`、`SOFT`、`WEAK`；`flushInterval` 为刷新毫秒数，`readOnly=true` 返回同一对象引用（更快但不可修改），`false` 返回序列化副本。
- 缓存失效：同一 namespace 中执行写操作会清空该 namespace 缓存；涉及多表 JOIN 时其他 namespace 的缓存不会自动失效，容易出现脏数据，因此多表关联或写入频繁的场景通常关闭二级缓存。
- `<select useCache="false">` 可单条禁用，`<insert flushCache="true">` 控制写后刷新。
- 生产环境更常用 Redis 等分布式缓存替代二级缓存，便于多实例共享与统一失效。

## 缓存查询顺序

二级缓存（namespace）→ 一级缓存（SqlSession）→ 数据库；写操作 → 清空一级与当前 namespace 二级缓存。
