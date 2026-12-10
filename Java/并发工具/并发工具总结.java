//并发工具的练习：CountDownLatch 倒计时、CyclicBarrier 循环栅栏、Semaphore 限流
//2026.12.07

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class 并发工具总结 {
	public static void main(String[] args) throws Exception {
		demoCountDownLatch();
		System.out.println("-----");
		demoCyclicBarrier();
		System.out.println("-----");
		demoSemaphore();
	}

	//CountDownLatch：主线程等 3 个子线程全部完成
	static void demoCountDownLatch() throws Exception {
		CountDownLatch latch = new CountDownLatch(3);
		for (int i = 1; i <= 3; i++) {
			final int n = i;
			new Thread(() -> {
				try { Thread.sleep(200); }
				catch (InterruptedException e) { Thread.currentThread().interrupt(); }
				System.out.println("任务" + n + " 完成");
				latch.countDown();
			}).start();
		}
		latch.await(3, TimeUnit.SECONDS);   // 等计数归零
		System.out.println("CountDownLatch: 全部完成, count=" + latch.getCount());
	}

	//CyclicBarrier：3 个线程互相等，两轮循环
	static void demoCyclicBarrier() throws Exception {
		CyclicBarrier barrier = new CyclicBarrier(3, () ->
			System.out.println("  barrierAction: 本轮三人都到了"));
		for (int i = 1; i <= 3; i++) {
			final int n = i;
			new Thread(() -> {
				for (int round = 1; round <= 2; round++) {
					System.out.println("线程" + n + " 第" + round + "阶段完成, 等待");
					try { barrier.await(); }
					catch (Exception e) { e.printStackTrace(); }
				}
			}).start();
		}
		Thread.sleep(1200);   // 给线程时间跑完两轮
		System.out.println("CyclicBarrier: 循环 2 轮, 当前等待数=" + barrier.getNumberWaiting());
	}

	//Semaphore：3 个许可限流，10 个线程抢
	static void demoSemaphore() throws Exception {
		Semaphore sem = new Semaphore(3);
		for (int i = 1; i <= 10; i++) {
			final int n = i;
			new Thread(() -> {
				try {
					sem.acquire();
					try {
						System.out.println("线程" + n + " 拿到许可, 剩余=" + sem.availablePermits());
						Thread.sleep(100);
					} finally { sem.release(); }
				} catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			}).start();
		}
		Thread.sleep(1000);
		System.out.println("Semaphore: 最终可用许可=" + sem.availablePermits());
	}
}
