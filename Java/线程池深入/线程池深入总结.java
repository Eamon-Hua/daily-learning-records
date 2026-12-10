//线程池深入的练习：任务队列对扩容的影响、四种拒绝策略、状态监控、关闭
//2026.12.08

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class 线程池深入总结 {
	public static void main(String[] args) throws Exception {
		//1. 有界队列：核心2 最大4 队列2 → 2核心+2队列+2非核心=6，第7个拒绝
		demoBoundedQueue();
		System.out.println("-----");
		//2. 无界队列：maximumPoolSize 失效，只有核心线程
		demoUnboundedQueue();
		System.out.println("-----");
		//3. 四种拒绝策略
		demoRejectPolicies();
		System.out.println("-----");
		//4. 状态监控
		demoMonitor();
	}

	static void demoBoundedQueue() throws Exception {
		ThreadPoolExecutor pool = new ThreadPoolExecutor(
			2, 4, 30, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(2),
			r -> { Thread t = new Thread(r); t.setDaemon(true); return t; },
			new ThreadPoolExecutor.AbortPolicy());
		for (int i = 1; i <= 6; i++) {
			final int n = i;
			pool.execute(() -> sleep(300));
			System.out.println("提交" + n + ": poolSize=" + pool.getPoolSize() + " queue=" + pool.getQueue().size());
		}
		try { pool.execute(() -> {}); }
		catch (java.util.concurrent.RejectedExecutionException e) {
			System.out.println("第7个被 AbortPolicy 拒绝");
		}
		pool.shutdown(); pool.awaitTermination(2, TimeUnit.SECONDS);
	}

	static void demoUnboundedQueue() throws Exception {
		ThreadPoolExecutor pool = new ThreadPoolExecutor(
			2, 8, 30, TimeUnit.SECONDS,
			new LinkedBlockingQueue<>(),   // 无界，永不触发扩容
			r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
		for (int i = 0; i < 6; i++) pool.execute(() -> sleep(200));
		Thread.sleep(50);
		System.out.println("无界队列: poolSize=" + pool.getPoolSize()
			+ " (核心2, 队列=" + pool.getQueue().size() + ", 不会扩到8)");
		pool.shutdown(); pool.awaitTermination(2, TimeUnit.SECONDS);
	}

	static void demoRejectPolicies() throws Exception {
		//CallerRunsPolicy：拒绝的任务由提交线程（main）执行
		ThreadPoolExecutor p = new ThreadPoolExecutor(
			1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
			r -> { Thread t = new Thread(r); t.setDaemon(true); return t; },
			new ThreadPoolExecutor.CallerRunsPolicy());
		p.execute(() -> sleep(300));   // 核心执行
		p.execute(() -> sleep(300));   // 入队
		long start = System.currentTimeMillis();
		p.execute(() -> System.out.println("CallerRunsPolicy: 被拒绝任务在 "
			+ Thread.currentThread().getName() + " 执行"));   // 队列满 → main 自己执行
		System.out.println("CallerRunsPolicy 在提交线程执行耗时=" + (System.currentTimeMillis()-start) + "ms");

		//DiscardPolicy 与 DiscardOldestPolicy 策略名
		System.out.println("其他策略: DiscardPolicy(静默丢弃) / DiscardOldestPolicy(丢最老的)");
		p.shutdown(); p.awaitTermination(2, TimeUnit.SECONDS);
	}

	static void demoMonitor() throws Exception {
		ThreadPoolExecutor pool = new ThreadPoolExecutor(
			2, 4, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2),
			r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
		for (int i = 0; i < 5; i++) pool.execute(() -> sleep(100));
		Thread.sleep(50);
		System.out.println("poolSize=" + pool.getPoolSize()
			+ " core=" + pool.getCorePoolSize()
			+ " max=" + pool.getMaximumPoolSize()
			+ " queue=" + pool.getQueue().size()
			+ " taskCount=" + pool.getTaskCount()
			+ " completed=" + pool.getCompletedTaskCount());
		pool.shutdown();
		System.out.println("shutdown 后 isShutdown=" + pool.isShutdown());
		pool.awaitTermination(2, TimeUnit.SECONDS);
		System.out.println("awaitTermination 后 isTerminated=" + pool.isTerminated());
	}

	static void sleep(long ms) {
		try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	}
}
