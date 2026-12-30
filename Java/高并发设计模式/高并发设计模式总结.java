//高并发设计模式练习：熔断器三态机、信号量舱壁隔离与降级兜底
//2026.12.24

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

public class 高并发设计模式总结 {
	static class CircuitBreaker {
		enum State { CLOSED, OPEN, HALF_OPEN }
		final int minRequests, windowSize, halfOpenProbes;
		final double failureThreshold;
		final long cooldownMs;
		State state = State.CLOSED;
		final Deque<Boolean> results = new ArrayDeque<>();
		int halfOpenSuccess = 0, halfOpenFail = 0;
		long openedAt = 0;

		CircuitBreaker(int windowSize, int minRequests, double failureThreshold, long cooldownMs, int halfOpenProbes) {
			this.windowSize = windowSize; this.minRequests = minRequests;
			this.failureThreshold = failureThreshold; this.cooldownMs = cooldownMs;
			this.halfOpenProbes = halfOpenProbes;
		}

		synchronized State state() {
			if (state == State.OPEN && System.currentTimeMillis() - openedAt >= cooldownMs) {
				state = State.HALF_OPEN;
				halfOpenSuccess = 0; halfOpenFail = 0;
				System.out.println("[CB] OPEN -> HALF_OPEN");
			}
			return state;
		}

		synchronized boolean allow() { return state() != State.OPEN; }

		synchronized void record(boolean success) {
			if (state == State.HALF_OPEN) {
				if (success) {
					if (++halfOpenSuccess >= halfOpenProbes) {
						state = State.CLOSED;
						results.clear();
						System.out.println("[CB] HALF_OPEN -> CLOSED");
					}
				} else if (++halfOpenFail > 0) {
					open();
				}
				return;
			}
			results.addLast(success);
			while (results.size() > windowSize) results.pollFirst();
			if (results.size() >= minRequests) {
				long failures = results.stream().filter(r -> !r).count();
				if ((double) failures / results.size() >= failureThreshold) open();
			}
		}

		void open() {
			state = State.OPEN;
			openedAt = System.currentTimeMillis();
			System.out.println("[CB] -> OPEN, cooldown=" + cooldownMs + "ms");
		}

		String call(Supplier<String> downstream, Supplier<String> fallback) {
			if (!allow()) return fallback.get();
			try {
				String r = downstream.get();
				record(true);
				return r;
			} catch (RuntimeException e) {
				record(false);
				return fallback.get();
			}
		}
	}

	static class Bulkhead {
		final Semaphore semaphore;
		Bulkhead(int permits) { semaphore = new Semaphore(permits); }
		String call(Supplier<String> task, Supplier<String> fallback) {
			if (!semaphore.tryAcquire()) return fallback.get();
			try { return task.get(); }
			finally { semaphore.release(); }
		}
	}

	public static void main(String[] args) throws Exception {
		CircuitBreaker cb = new CircuitBreaker(10, 4, 0.5, 300, 2);
		Supplier<String> failing = () -> { throw new IllegalStateException("下游超时"); };
		Supplier<String> fallback = () -> "降级结果";
		for (int i = 0; i < 6; i++) {
			System.out.println("请求" + i + " -> " + cb.call(failing, fallback) + " state=" + cb.state());
		}
		Thread.sleep(350);
		System.out.println("冷却后放行探测: " + cb.call(() -> "下游正常", fallback));
		System.out.println("第二次探测: " + cb.call(() -> "下游正常", fallback) + " state=" + cb.state());

		Bulkhead bh = new Bulkhead(2);
		ExecutorService pool = Executors.newFixedThreadPool(4);
		for (int i = 0; i < 4; i++) {
			final int id = i;
			pool.submit(() -> System.out.println("任务" + id + " -> " + bh.call(() -> {
				try { Thread.sleep(100); } catch (InterruptedException ignored) {}
				return "正常处理";
			}, () -> "舱壁拒绝")));
		}
		pool.shutdown();
		pool.awaitTermination(2, TimeUnit.SECONDS);
	}
}
