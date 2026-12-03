//CAS 与原子类的练习，AtomicInteger、CAS 循环、ABA、LongAdder 并发计数
//2026.12.02

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicStampedReference;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.CountDownLatch;

public class CAS与原子类总结 {
	public static void main(String[] args) throws Exception {
		//AtomicInteger 基本操作
		AtomicInteger n = new AtomicInteger(5);
		System.out.println("初始值:" + n.get());
		System.out.println("incrementAndGet:" + n.incrementAndGet());
		System.out.println("getAndIncrement:" + n.getAndIncrement());
		System.out.println("addAndGet(10):" + n.addAndGet(10));
		System.out.println("compareAndSet(17,100):" + n.compareAndSet(17, 100) + " 结果:" + n.get());
		System.out.println("updateAndGet(x*2):" + n.updateAndGet(x -> x * 2));

		//多线程累加：10 个线程各加 1000 次
		并发累加测试();

		//ABA 问题：值被改回原值后，CAS 仍然成功
		//用字符串字面量：常量池保证同一引用，排除 Integer 缓存(-128~127)对 == 比较的干扰
		AtomicStampedReference<String> ref = new AtomicStampedReference<>("A", 0);
		int oldStamp = ref.getStamp();
		ref.compareAndSet("A", "B", oldStamp, oldStamp + 1);       // A -> B
		ref.compareAndSet("B", "A", oldStamp + 1, oldStamp + 2);   // B -> A，值回到 "A" 但版本是 2
		int 最新戳 = ref.getStamp();
		boolean aba成功 = ref.compareAndSet("A", "C", oldStamp, oldStamp + 1); // 用旧版本戳 CAS，应失败
		System.out.println("ABA 用旧版本戳 CAS 成功:" + aba成功 + " 当前值:" + ref.getReference() + " 版本:" + 最新戳);
		boolean 正确版本成功 = ref.compareAndSet("A", "C", 最新戳, 最新戳 + 1);
		System.out.println("用最新版本戳 CAS 成功:" + 正确版本成功 + " 当前值:" + ref.getReference());

		//LongAdder 高并发计数
		LongAdder adder = new LongAdder();
		CountDownLatch latch = new CountDownLatch(10);
		for (int i = 0; i < 10; i++) {
			new Thread(() -> {
				for (int j = 0; j < 1000; j++) adder.increment();
				latch.countDown();
			}).start();
		}
		latch.await();
		System.out.println("LongAdder 10×1000 累加:" + adder.sum());
	}

	static void 并发累加测试() throws Exception {
		AtomicInteger counter = new AtomicInteger();
		CountDownLatch latch = new CountDownLatch(10);
		long start = System.currentTimeMillis();
		for (int i = 0; i < 10; i++) {
			new Thread(() -> {
				for (int j = 0; j < 10000; j++) counter.incrementAndGet();
				latch.countDown();
			}).start();
		}
		latch.await();
		System.out.println("AtomicInteger 10×10000:" + counter.get()
			+ " 耗时:" + (System.currentTimeMillis() - start) + "ms");
	}
}
