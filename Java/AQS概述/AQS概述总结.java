//AQS 概述的练习，ReentrantLock/CountDownLatch/Semaphore 的行为与公平性
//2026.12.02

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class AQS概述总结 {
	public static void main(String[] args) throws Exception {
		// ReentrantLock：可重入 + 公平/非公平（AQS 独占模式）
		ReentrantLock lock = new ReentrantLock();  // 默认非公平
		System.out.println("是否公平锁:" + lock.isFair());
		lock.lock();
		lock.lock();    // 可重入，state 从 1 累加到 2
		System.out.println("重入次数(state):" + lock.getHoldCount());
		lock.unlock();
		System.out.println("一次 unlock 后持有:" + lock.isHeldByCurrentThread());
		lock.unlock();  // state 归零，真正释放
		System.out.println("全部释放后持有:" + lock.isHeldByCurrentThread());

		// tryLock 不阻塞，拿不到立即返回
		System.out.println("tryLock:" + lock.tryLock());
		lock.unlock();

		// CountDownLatch：AQS 共享模式，计数归零唤醒所有等待线程
		CountDownLatch latch = new CountDownLatch(3);
		for (int i = 1; i <= 3; i++) {
			final int n = i;
			new Thread(() -> {
				System.out.println("任务" + n + " 完成");
				latch.countDown();   // releaseShared
			}).start();
		}
		latch.await();   // 计数归零前阻塞
		System.out.println("CountDownLatch 归零，主线程继续");

		// Semaphore：共享模式，多个许可
		Semaphore sem = new Semaphore(2);
		sem.acquire();
		sem.acquire();
		System.out.println("拿到 2 个许可后剩余:" + sem.availablePermits());
		new Thread(() -> {
			try {
				sem.acquire();
				System.out.println("子线程拿到第 3 个许可");
				sem.release();
			} catch (InterruptedException e) { Thread.currentThread().interrupt(); }
		}).start();
		Thread.sleep(100);
		sem.release();
		Thread.sleep(100);
		System.out.println("归还后剩余:" + sem.availablePermits());
	}
}
