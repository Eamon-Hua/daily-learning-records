//并发集合源码练习：LongAdder 分段累加与 AtomicLong 对比、computeIfAbsent 与写时复制
//2026.12.30

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class 并发集合源码总结 {
	public static void main(String[] args) throws Exception {
		int threads = 4, loops = 50_000;
		AtomicLong atomic = new AtomicLong();
		LongAdder adder = new LongAdder();
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		CountDownLatch latch = new CountDownLatch(threads);
		long t0 = System.nanoTime();
		for (int t = 0; t < threads; t++) {
			pool.submit(() -> {
				for (int i = 0; i < loops; i++) { atomic.incrementAndGet(); adder.increment(); }
				latch.countDown();
			});
		}
		latch.await();
		long elapsedMs = (System.nanoTime() - t0) / 1_000_000;
		System.out.println("期望=" + (threads * loops) + " AtomicLong=" + atomic.get() + " LongAdder=" + adder.sum() + " 耗时=" + elapsedMs + "ms");

		ConcurrentHashMap<String, AtomicInteger> counts = new ConcurrentHashMap<>();
		for (int i = 0; i < 8; i++) {
			pool.submit(() -> {
				for (int j = 0; j < 1000; j++) counts.computeIfAbsent("key", k -> new AtomicInteger()).incrementAndGet();
			});
		}
		pool.shutdown();
		pool.awaitTermination(5, TimeUnit.SECONDS);
		System.out.println("computeIfAbsent 计数=" + counts.get("key").get() + "（期望 8000）");

		CopyOnWriteArrayList<Integer> cow = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
		Iterator<Integer> it = cow.iterator();
		cow.add(4);
		List<Integer> snapshot = new ArrayList<>();
		while (it.hasNext()) snapshot.add(it.next());
		System.out.println("写时复制迭代器快照=" + snapshot + " 当前集合=" + cow);
	}
}
