//线程池的练习，七大参数、执行流程、四种拒绝策略、submit 与 execute 的异常差异
//2026.11.30

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class 线程池总结 {
	public static void main(String[] args) throws Exception {
		//核心 2、最大 4、队列 2：可同时容纳 2 核心 + 2 队列 + 2 非核心 = 6 个任务，第 7 个触发拒绝
		ThreadPoolExecutor pool = new ThreadPoolExecutor(
			2, 4, 30, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(2),
			new 命名工厂("demo"),
			new ThreadPoolExecutor.AbortPolicy()
		);
		System.out.println("核心参数: core=2 max=4 queue=2");

		//依次提交 6 个任务：2 核心执行 → 2 入队 → 2 创建非核心线程
		for (int i = 1; i <= 6; i++) {
			final int n = i;
			pool.execute(() -> {
				System.out.println("任务" + n + " 由 " + Thread.currentThread().getName() + " 执行");
				try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			});
			System.out.println("提交" + n + " 后: poolSize=" + pool.getPoolSize()
				+ " queue=" + pool.getQueue().size());
		}

		//第 7 个任务：AbortPolicy 抛异常
		try {
			pool.execute(() -> {});
		} catch (java.util.concurrent.RejectedExecutionException e) {
			System.out.println("第 7 个任务被 AbortPolicy 拒绝");
		}

		pool.shutdown();
		pool.awaitTermination(3, TimeUnit.SECONDS);
		System.out.println("shutdown 后: isTerminated=" + pool.isTerminated());

		//CallerRunsPolicy：被拒绝的任务由主线程自己执行
		ThreadPoolExecutor p2 = new ThreadPoolExecutor(
			1, 1, 0, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(1),
			new ThreadPoolExecutor.CallerRunsPolicy()
		);
		for (int i = 1; i <= 4; i++) {
			final int n = i;
			p2.execute(() -> System.out.println("CallerRuns 任务" + n + " 在 " + Thread.currentThread().getName()));
		}
		p2.shutdown();
		p2.awaitTermination(3, TimeUnit.SECONDS);

		//自定义拒绝策略：记录后丢弃
		ThreadPoolExecutor p3 = new ThreadPoolExecutor(
			1, 1, 0, TimeUnit.SECONDS,
			new ArrayBlockingQueue<>(1),
			(Runnable r, ThreadPoolExecutor e) ->
				System.out.println("自定义拒绝: poolSize=" + e.getPoolSize())
		);
		for (int i = 0; i < 4; i++) p3.execute(() -> {});
		p3.shutdown();
		p3.awaitTermination(3, TimeUnit.SECONDS);

		//execute 的异常会打印，submit 的异常被吞进 Future
		ThreadPoolExecutor p4 = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new SynchronousQueue<>());
		p4.execute(() -> { throw new RuntimeException("execute 异常会输出"); });
		Thread.sleep(200);
		var f = p4.submit(() -> { throw new IllegalStateException("submit 异常默认看不到"); });
		try {
			f.get();
		} catch (java.util.concurrent.ExecutionException e) {
			System.out.println("submit 异常只有 get 才拿到:" + e.getCause().getMessage());
		}
		p4.shutdown();
		p4.awaitTermination(3, TimeUnit.SECONDS);
	}
}

//线程工厂：给线程命名，排查问题时线程名可读
class 命名工厂 implements ThreadFactory {
	private final String 前缀;
	private final AtomicInteger 序号 = new AtomicInteger(1);
	命名工厂(String 前缀) { this.前缀 = 前缀; }
	@Override
	public Thread newThread(Runnable r) {
		Thread t = new Thread(r, 前缀 + "-" + 序号.getAndIncrement());
		t.setDaemon(false);
		return t;
	}
}
