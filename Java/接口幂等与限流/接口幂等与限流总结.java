//接口幂等与限流练习：幂等键去重、状态机约束、滑动窗口与令牌桶实现
//2026.12.23

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

public class 接口幂等与限流总结 {
	// 幂等键去重表：同一 requestId 返回首次处理结果
	static class IdempotentStore {
		final Map<String, String> results = new ConcurrentHashMap<>();
		String execute(String requestId, Supplier<String> action) {
			String existing = results.putIfAbsent(requestId, "处理中");
			if (existing != null) return existing.equals("处理中") ? "重复请求(" + requestId + ")" : existing;
			String result = action.get();
			results.put(requestId, result);
			return result;
		}
	}

	// 状态机约束：仅有 UNPAID -> PAID 允许更新
	static class Order {
		String id;
		String status;
		Order(String id, String status) { this.id = id; this.status = status; }
		boolean pay() {
			if (!"UNPAID".equals(status)) return false;
			status = "PAID";
			return true;
		}
	}

	// 滑动窗口限流
	static class SlidingWindowLimiter {
		final int limit;
		final long windowMs;
		final Deque<Long> times = new ArrayDeque<>();
		SlidingWindowLimiter(int limit, long windowMs) { this.limit = limit; this.windowMs = windowMs; }
		synchronized boolean allow() {
			long now = System.currentTimeMillis();
			while (!times.isEmpty() && now - times.peekFirst() >= windowMs) times.pollFirst();
			if (times.size() >= limit) return false;
			times.addLast(now);
			return true;
		}
	}

	// 令牌桶限流
	static class TokenBucket {
		final double capacity, refillPerSec;
		double tokens;
		long lastNanos;
		TokenBucket(double capacity, double refillPerSec) {
			this.capacity = capacity; this.refillPerSec = refillPerSec;
			this.tokens = capacity; this.lastNanos = System.nanoTime();
		}
		synchronized boolean tryAcquire() {
			long now = System.nanoTime();
			tokens = Math.min(capacity, tokens + (now - lastNanos) / 1_000_000_000.0 * refillPerSec);
			lastNanos = now;
			if (tokens < 1.0) return false;
			tokens -= 1.0;
			return true;
		}
	}

	public static void main(String[] args) throws Exception {
		IdempotentStore store = new IdempotentStore();
		System.out.println(store.execute("REQ-001", () -> "扣款成功:100"));
		System.out.println(store.execute("REQ-001", () -> "扣款成功:100"));
		System.out.println(store.execute("REQ-002", () -> "扣款成功:200"));

		Order order = new Order("O1001", "UNPAID");
		System.out.println("首次支付=" + order.pay() + " 状态=" + order.status + " 重复支付=" + order.pay());

		SlidingWindowLimiter sw = new SlidingWindowLimiter(5, 1000);
		int swPass = 0;
		for (int i = 0; i < 8; i++) if (sw.allow()) swPass++;
		System.out.println("滑动窗口 8 次请求放行=" + swPass);

		TokenBucket tb = new TokenBucket(5, 2);
		int tbPass = 0;
		for (int i = 0; i < 8; i++) if (tb.tryAcquire()) tbPass++;
		System.out.println("令牌桶 8 次请求放行=" + tbPass + " (桶容量 5)");
		Thread.sleep(600);
		System.out.println("等待 600ms 后放行=" + tb.tryAcquire());
	}
}
