//项目规范与异常处理练习：业务异常、全局异常处理器、统一返回与日志级别占位符
//2026.12.17

import java.util.*;

public class 项目规范与异常处理总结 {
	static class BizException extends RuntimeException {
		final int code;
		BizException(int code, String message) { super(message); this.code = code; }
	}
	static class Result<T> {
		int code; String message; T data; long timestamp = System.currentTimeMillis();
		Result(int code, String message, T data) { this.code=code; this.message=message; this.data=data; }
		public String toString() { return "{code=" + code + ", message='" + message + "', data=" + data + "}"; }
	}

	//极简日志器：支持级别与占位符
	static class Logger {
		int level;   // 1=INFO 2=WARN 3=ERROR
		Logger(int level) { this.level = level; }
		void log(int lv, String tag, String template, Object... args) {
			if (lv < level) return;   //级别关闭时不拼接字符串
			String msg = template;
			for (Object a : args) msg = msg.replaceFirst("\\{\\}", String.valueOf(a));
			System.out.println("[" + tag + "] " + msg);
		}
		void info(String t, Object... a) { log(1, "INFO", t, a); }
		void warn(String t, Object... a) { log(2, "WARN", t, a); }
		void error(String t, Throwable e) { log(3, "ERROR", t + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage()); }
	}

	//全局异常处理器
	static class GlobalExceptionHandler {
		Logger log = new Logger(1);
		Result<Void> handle(Throwable e) {
			if (e instanceof BizException be) {
				log.warn("业务异常 code={}, msg={}", be.code, be.getMessage());
				return new Result<>(be.code, be.getMessage(), null);
			}
			if (e instanceof IllegalArgumentException) {
				log.warn("参数校验失败: {}", e.getMessage());
				return new Result<>(400, e.getMessage(), null);
			}
			log.error("系统异常", e);
			return new Result<>(500, "系统繁忙", null);
		}
	}

	//Service 层
	static class OrderService {
		Logger log = new Logger(1);
		GlobalExceptionHandler handler = new GlobalExceptionHandler();
		Map<Long, String> orders = new HashMap<>();

		Object create(long userId, String item) {
			log.info("创建订单 userId={}, item={}", userId, item);
			try {
				if (item == null || item.isBlank()) throw new IllegalArgumentException("商品不能为空");
				if (orders.containsValue(item)) throw new BizException(409, "重复下单");
				if (item.equals("故障商品")) throw new RuntimeException("模拟数据库连接失败");
				orders.put((long) orders.size() + 1, item);
				return new Result<>(201, "Created", orders.size());
			} catch (Exception e) {
				return handler.handle(e);
			}
		}
	}

	public static void main(String[] args) {
		OrderService service = new OrderService();
		System.out.println("  -> " + service.create(1001, "血常规"));
		System.out.println("  -> " + service.create(1001, "血常规"));
		System.out.println("  -> " + service.create(1001, ""));
		System.out.println("  -> " + service.create(1001, "故障商品"));
	}
}
