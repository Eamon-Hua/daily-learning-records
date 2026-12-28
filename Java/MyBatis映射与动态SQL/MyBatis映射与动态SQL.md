# Java MyBatis：Mapper 接口、XML 映射与动态 SQL

记于 2026.12.15

## 核心结构

- **SqlSessionFactory**：由 `SqlSessionFactoryBuilder` 解析全局配置（mybatis-config.xml 或 Spring Boot 配置）构建，管理数据库连接池与映射注册，一个应用通常单例。
- **SqlSession**：一次数据库会话，通过 `openSession()` 获取，非线程安全，用完关闭；Spring 集成下由 `SqlSessionTemplate` 管理并与事务绑定。
- **Mapper 接口**：定义方法签名，MyBatis 用 JDK 动态代理生成实现类，方法名与 XML 中的 `id` 对应。
- **Mapper XML**：`namespace` 与 Mapper 接口全限定名一致，`<select>/<insert>/<update>/<delete>` 的 `id` 与方法名一致，参数类型与返回值类型由 `parameterType`/`resultType`/`resultMap` 声明。

```xml
<mapper namespace="com.example.mapper.UserMapper">
  <select id="selectById" resultType="com.example.entity.User">
    SELECT id, name, age FROM t_user WHERE id = #{id}
  </select>
</mapper>
```

## 参数与 #{} / ${}

- `#{property}`：预编译参数占位（`?`），走 PreparedStatement，防止 SQL 注入，支持类型处理器与 JDBC 类型指定 `#{age,jdbcType=INTEGER}`。
- `${column}`：字符串直接拼接，用于动态表名、列名、排序方向等无法预编译的位置；值来自外部时必须白名单校验。
- 单参数直接用 `#{任意名}`；多参数用 `@Param("name")` 标注，或封装为 DTO/Map。
- 集合参数：List/Array 可用 `@Param("ids")` 包装后在 XML 中引用 `ids`。

## 动态 SQL 标签

| 标签 | 作用 |
|---|---|
| `<if test="...">` | 条件拼接片段，OGNL 表达式 |
| `<where>` | 有条件才生成 WHERE，自动去掉开头多余的 AND/OR |
| `<set>` | UPDATE 时生成 SET，自动去掉末尾逗号 |
| `<choose>/<when>/<otherwise>` | 多分支互斥选择，类似 switch |
| `<foreach collection="..." item="..." open="(" separator="," close=")">` | 遍历集合，常用于 `IN` 与批量插入 |
| `<trim prefix="" suffix="" prefixOverrides="" suffixOverrides="">` | 自定义前后缀与覆盖 |
| `<bind name="" value="">` | 绑定 OGNL 表达式结果，如模糊查询 `LIKE '%' + name + '%'` |
| `<sql id="">` + `<include refid="">` | 抽取可复用 SQL 片段 |

```xml
<select id="selectByCondition" resultType="User">
  SELECT id, name, age FROM t_user
  <where>
    <if test="name != null and name != ''">AND name LIKE CONCAT('%', #{name}, '%')</if>
    <if test="minAge != null">AND age &gt;= #{minAge}</if>
    <choose>
      <when test="dept != null">AND dept = #{dept}</when>
      <otherwise>AND is_deleted = 0</otherwise>
    </choose>
  </where>
</select>

<delete id="deleteByIds">
  DELETE FROM t_user WHERE id IN
  <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
</delete>
```

## 批量插入与主键回填

- `<foreach>` 拼接多组 VALUES 一次执行，注意 SQL 长度上限；超大批量可用 `ExecutorType.BATCH` 分批 `flushStatements()`。
- `useGeneratedKeys="true" keyProperty="id"` 让自增主键回填到入参对象的 `id` 属性。
- XML 中 `<`、`>` 等符号需转义（`&lt;`、`&gt;`）或包在 `<![CDATA[ ... ]]>` 中。

## 注解方式与 XML 的选择

- 简单 CRUD 可用 `@Select`/`@Insert`/`@Update`/`@Delete`；复杂 SQL、动态条件、结果映射统一放 XML。
- Spring Boot 通过 `mapper-locations: classpath*:/mapper/**/*.xml` 指定 XML 位置，并在启动类用 `@MapperScan` 扫描接口。
