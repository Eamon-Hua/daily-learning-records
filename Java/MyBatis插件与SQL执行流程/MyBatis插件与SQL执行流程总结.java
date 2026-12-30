//MyBatis 插件与 SQL 执行流程练习：动态代理责任链改写 SQL 并记录参数与耗时
//2026.12.22

import java.lang.reflect.*;
import java.lang.annotation.*;
import java.util.*;

public class MyBatis插件与SQL执行流程总结 {
	interface StatementHandler {
		String prepare(String sql);
	}

	static class RoutingStatementHandler implements StatementHandler {
		public String prepare(String sql) { return "PREPARED: " + sql; }
	}

	static class BoundSql {
		String sql;
		List<Object> params = new ArrayList<>();
		BoundSql(String sql, Object... params) { this.sql = sql; this.params.addAll(Arrays.asList(params)); }
	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface Signature { Class<?> type(); String method(); }

	@Retention(RetentionPolicy.RUNTIME)
	@interface Intercepts { Signature[] value(); }

	interface Interceptor {
		Object intercept(Object target, Method method, Object[] args) throws Throwable;
		default Object plugin(Object target) {
			return Proxy.newProxyInstance(target.getClass().getClassLoader(),
				target.getClass().getInterfaces(), (proxy, m, a) -> {
					Intercepts ann = getClass().getAnnotation(Intercepts.class);
					for (Signature s : ann.value()) {
						if (s.type().isInstance(target) && s.method().equals(m.getName())) {
							return intercept(target, m, a);
						}
					}
					return m.invoke(target, a);
				});
		}
	}

	@Intercepts(@Signature(type = StatementHandler.class, method = "prepare"))
	static class PageInterceptor implements Interceptor {
		final int offset, limit;
		PageInterceptor(int offset, int limit) { this.offset = offset; this.limit = limit; }
		public Object intercept(Object target, Method method, Object[] args) throws Throwable {
			String sql = (String) args[0];
			String paged = sql.replaceAll(";\\s*$", "") + " LIMIT " + offset + ", " + limit;
			System.out.println("[PageInterceptor] SQL 改写为: " + paged);
			return method.invoke(target, paged);
		}
	}

	@Intercepts(@Signature(type = StatementHandler.class, method = "prepare"))
	static class CostInterceptor implements Interceptor {
		public Object intercept(Object target, Method method, Object[] args) throws Throwable {
			long start = System.nanoTime();
			try { return method.invoke(target, args); }
			finally { System.out.println("[CostInterceptor] " + ((System.nanoTime() - start) / 1000) + " us"); }
		}
	}

	public static void main(String[] args) {
		StatementHandler handler = new RoutingStatementHandler();
		handler = (StatementHandler) new PageInterceptor(20, 10).plugin(handler);
		handler = (StatementHandler) new CostInterceptor().plugin(handler);

		BoundSql boundSql = new BoundSql("SELECT id, name FROM lab_result WHERE dept = ? ORDER BY id DESC;", "检验科");
		System.out.println("原始 SQL: " + boundSql.sql + " 参数=" + boundSql.params);
		System.out.println(handler.prepare(boundSql.sql));
	}
}
