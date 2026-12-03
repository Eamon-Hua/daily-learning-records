//ThreadLocal 的练习，线程隔离、withInitial、remove、InheritableThreadLocal
//2026.12.02

import java.text.SimpleDateFormat;
import java.util.Date;

public class ThreadLocal总结 {
	// 每个线程一份 SimpleDateFormat，避免共享实例的线程安全问题
	private static final ThreadLocal<SimpleDateFormat> SDF =
		ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

	// 线程内共享的用户上下文
	private static final ThreadLocal<String> 用户上下文 = new ThreadLocal<>();

	private static final InheritableThreadLocal<String> 可继承 =
		new InheritableThreadLocal<>();

	public static void main(String[] args) throws Exception {
		// 线程隔离：同一 ThreadLocal 对象在不同线程各存各的
		ThreadLocal<String> tl = new ThreadLocal<>();
		tl.set("主线程的值");
		System.out.println("主线程:" + tl.get());

		Thread t1 = new Thread(() -> {
			System.out.println("子线程1 初始值(未 set):" + tl.get());
			tl.set("子线程1的值");
			System.out.println("子线程1 set 后:" + tl.get());
		});
		t1.start();
		t1.join();
		System.out.println("主线程不受影响:" + tl.get());
		tl.remove();

		// 多个任务在线程池里复用线程：必须 remove 清理
		var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
		for (int i = 0; i < 4; i++) {
			final int n = i;
			pool.execute(() -> {
				用户上下文.set("用户" + n);
				System.out.println("任务" + n + " 上下文:" + 用户上下文.get()
					+ " 格式化:" + SDF.get().format(new Date(0)));
				用户上下文.remove();   // 用完清理，线程复用时不留旧值
			});
		}
		pool.shutdown();
		pool.awaitTermination(3, java.util.concurrent.TimeUnit.SECONDS);

		// InheritableThreadLocal：子线程创建时继承父线程的值
		可继承.set("父线程值");
		new Thread(() -> System.out.println("子线程继承:" + 可继承.get())).start();
		Thread.sleep(100);
		可继承.remove();
	}
}
