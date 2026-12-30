//异步编排与 CompletableFuture 练习：并行聚合、组合变换、异常兜底与超时控制
//2026.12.31

import java.util.concurrent.*;

public class 异步编排与CompletableFuture总结 {
	static String queryUser(Long id) {
		sleep(60);
		return "用户-" + id;
	}
	static double queryBalance(Long id) {
		sleep(80);
		return id * 12.5;
	}
	static void sleep(long ms) {
		try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	}

	public static void main(String[] args) throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(4, r -> {
			Thread t = new Thread(r, "biz-async");
			t.setDaemon(true);
			return t;
		});
		try {
			long t0 = System.nanoTime();
			CompletableFuture<String> userFuture = CompletableFuture.supplyAsync(() -> queryUser(1001L), pool);
			CompletableFuture<Double> balanceFuture = CompletableFuture.supplyAsync(() -> queryBalance(1001L), pool);
			String result = userFuture.thenCombine(balanceFuture, (u, b) -> u + " 余额=" + b)
				.orTimeout(1, TimeUnit.SECONDS)
				.join();
			System.out.println("并行聚合结果=" + result + " 耗时=" + (System.nanoTime() - t0) / 1_000_000 + "ms");

			CompletableFuture<Integer> ok = CompletableFuture.supplyAsync(() -> 10, pool)
				.thenApply(x -> x * 2);
			CompletableFuture<Integer> failed = CompletableFuture.<Integer>supplyAsync(() -> {
				throw new IllegalStateException("下游不可用");
			}, pool).exceptionally(ex -> -1);
			System.out.println("正常链=" + ok.join() + " 异常兜底=" + failed.join());

			CompletableFuture<String> timedOut = CompletableFuture.supplyAsync(() -> {
				sleep(500);
				return "慢结果";
			}, pool).completeOnTimeout("超时兜底", 100, TimeUnit.MILLISECONDS);
			System.out.println("超时控制=" + timedOut.join());
		} finally {
			pool.shutdownNow();
		}
	}
}
