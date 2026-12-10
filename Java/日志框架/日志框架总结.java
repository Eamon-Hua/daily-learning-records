//日志框架的练习：门面模式、slf4j 的 Logger 用法、占位符 {}、日志级别、简单日志器模拟
//2026.12.04

import java.util.HashMap;
import java.util.Map;

public class 日志框架总结 {
	//模拟 slf4j 门面：定义统一接口，底层实现可替换
	interface Logger {
		void debug(String format, Object... args);
		void info(String format, Object... args);
		void error(String format, Object... args);
	}

	//模拟一个实现类：按级别阈值过滤 + 占位符替换
	static class SimpleLogger implements Logger {
		private final String name;
		private int level = 2;   // TRACE=0 DEBUG=1 INFO=2 WARN=3 ERROR=4
		private final Map<String, Integer> levels = new HashMap<>();

		SimpleLogger(String name) { this.name = name; }

		private void log(int lv, String lvName, String format, Object... args) {
			if (lv < level) return;   // 低于阈值不输出
			String msg = format;
			for (Object a : args) msg = msg.replaceFirst("\\{\\}", String.valueOf(a));
			System.out.println("[" + name + "] " + lvName + " " + msg);
		}
		public void debug(String format, Object... args) { log(1, "DEBUG", format, args); }
		public void info(String format, Object... args)  { log(2, "INFO", format, args); }
		public void error(String format, Object... args) { log(4, "ERROR", format, args); }
	}

	public static void main(String[] args) {
		//通过门面拿到 Logger（实际项目用 LoggerFactory.getLogger(Xxx.class)）
		Logger log = new SimpleLogger("com.demo.OrderService");
		log.debug("调试: id={}", 1001);
		log.info("用户 {} 下单成功, 金额={}", "张三", 199.5);
		log.error("处理失败: {}", "连接超时");

		System.out.println("---");
		//级别过滤：DEBUG 被阈值挡掉
		SimpleLogger l2 = new SimpleLogger("filter.demo");
		l2.level = 2;   // INFO
		l2.debug("这条 DEBUG 不会输出");
		l2.info("这条 INFO 会输出");

		System.out.println("---");
		//占位符 vs 字符串拼接：级别未开启时，拼接仍会执行，占位符不会
		boolean debugOn = false;
		String name = "李四";
		if (debugOn) System.out.println("拼接(总会算): x=" + name);   // 无论如何都拼接
		//slf4j 的 log.debug("x={}", name) 在级别关闭时不拼接；此处用 System.out 无占位符重载，仅示意
		System.out.println("占位符写法(log.debug(\"x={}\", name))在级别关闭时不拼接字符串，避免无谓开销");
	}
}
