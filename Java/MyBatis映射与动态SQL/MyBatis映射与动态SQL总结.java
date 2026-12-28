//MyBatis 映射与动态 SQL 练习：用无依赖方式模拟 Mapper 代理、#{} 预编译、<where>/<if>/<foreach> 拼接
//2026.12.15

import java.lang.reflect.*;
import java.util.*;

public class MyBatis映射与动态SQL总结 {
	//模拟Mapper接口与XML中的SQL模板
	interface UserMapper {
		List<String> selectByCondition(Map<String,Object> cond);
		int deleteByIds(List<Integer> ids);
	}

	//模拟 SqlSession + XML 动态 SQL 引擎
	static class SqlSession {
		//模拟 <where> + <if> + <choose>
		String buildSelect(Map<String,Object> cond, List<Object> params) {
			StringBuilder sql = new StringBuilder("SELECT id, name, age FROM t_user");
			List<String> parts = new ArrayList<>();
			if (cond.get("name") != null && !"".equals(cond.get("name"))) {
				parts.add("AND name LIKE ?"); params.add("%" + cond.get("name") + "%");
			}
			if (cond.get("minAge") != null) {
				parts.add("AND age >= ?"); params.add(cond.get("minAge"));
			}
			if (cond.get("dept") != null) {
				parts.add("AND dept = ?"); params.add(cond.get("dept"));
			} else {
				parts.add("AND is_deleted = 0");   //<otherwise>
			}
			if (!parts.isEmpty()) {
				sql.append(" WHERE ").append(String.join(" ", parts).replaceFirst("^AND ", ""));
			}
			return sql.toString();
		}

		//模拟 <foreach open="(" separator="," close=")">
		String buildDelete(List<Integer> ids, List<Object> params) {
			StringBuilder sql = new StringBuilder("DELETE FROM t_user WHERE id IN (");
			for (int i = 0; i < ids.size(); i++) {
				if (i > 0) sql.append(",");
				sql.append("?");
				params.add(ids.get(i));
			}
			return sql.append(")").toString();
		}

		//JDK 动态代理生成 Mapper 实现
		@SuppressWarnings("unchecked")
		<T> T getMapper(Class<T> iface) {
			return (T) Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, (proxy, method, args) -> {
				List<Object> params = new ArrayList<>();
				String sql;
				switch (method.getName()) {
					case "selectByCondition": sql = buildSelect((Map<String,Object>) args[0], params); break;
					case "deleteByIds": sql = buildDelete((List<Integer>) args[0], params); break;
					default: throw new UnsupportedOperationException(method.getName());
				}
				System.out.println("  SQL: " + sql);
				System.out.println("  预编译参数(#{}): " + params);
				if (method.getReturnType() == int.class) return params.size();
				return List.of("1:张三", "2:李四");
			});
		}
	}

	public static void main(String[] args) {
		SqlSession session = new SqlSession();
		UserMapper mapper = session.getMapper(UserMapper.class);

		Map<String,Object> cond = new HashMap<>();
		System.out.println("条件1: 空条件 -> <where> 去掉开头 AND，" +
			"<choose> 走 otherwise");
		mapper.selectByCondition(cond);

		cond.put("name", "张"); cond.put("minAge", 20); cond.put("dept", "技术部");
		System.out.println("条件2: name + minAge + dept 全部命中");
		mapper.selectByCondition(cond);

		System.out.println("批量删除 -> <foreach> 生成 IN 占位符：行数=" + mapper.deleteByIds(List.of(1, 3, 5)));

		//${} 与 #{} 的区别
		String column = "name";
		System.out.println("${column} 直接拼接: SELECT * FROM t_user ORDER BY " + column);
		System.out.println("#{name} 预编译: SELECT * FROM t_user WHERE name = ?  参数=['张三']");
	}
}
