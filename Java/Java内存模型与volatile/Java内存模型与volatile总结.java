//Java 内存模型与 volatile 练习：可见性验证与复合操作非原子性对比
//2026.12.29

import java.util.concurrent.atomic.AtomicInteger;

public class Java内存模型与volatile总结 {
	static class Worker implements Runnable {
		volatile boolean stopped = false;
		int plainCount = 0;
		volatile int volatileCount = 0;
		AtomicInteger atomicCount = new AtomicInteger();

		public void run() {
			while (!stopped) {
				plainCount++;
				volatileCount++;
				atomicCount.incrementAndGet();
				try { Thread.sleep(1); } catch (InterruptedException ignored) {}
			}
		}
	}

	public static void main(String[] args) throws Exception {
		Worker w = new Worker();
		Thread t = new Thread(w, "jmm-worker");
		t.start();
		Thread.sleep(100);
		w.stopped = true; // volatile 写，保证另一线程可见
		t.join();
		System.out.println("停止标记可见，循环次数 plain=" + w.plainCount + " volatile=" + w.volatileCount + " atomic=" + w.atomicCount.get());

		int threads = 4, loops = 20_000;
		int[] plain = {0};
		VolatileBox vb = new VolatileBox();
		AtomicInteger atomic = new AtomicInteger();
		Thread[] ts = new Thread[threads];
		for (int i = 0; i < threads; i++) {
			ts[i] = new Thread(() -> {
				for (int j = 0; j < loops; j++) {
					plain[0]++;
					vb.value++;
					atomic.incrementAndGet();
				}
			});
			ts[i].start();
		}
		for (Thread th : ts) th.join();
		System.out.println("期望=" + threads * loops + " 普通int=" + plain[0]
			+ " volatile int=" + vb.value + " AtomicInteger=" + atomic.get());
	}

	static class VolatileBox { volatile int value = 0; }
}
