//ThreadLocal 源码的练习：线程隔离、弱引用 key、remove 清理、模拟 ThreadLocalMap 结构
//2026.12.08

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadLocal源码总结 {
	//模拟源码里的 Entry：key 是弱引用，value 是强引用
	static class Entry extends WeakReference<Object> {
		Object value;
		Entry(Object key, Object value) { super(key); this.value = value; }
	}

	public static void main(String[] args) throws Exception {
		//1. 线程隔离：同一个 ThreadLocal，不同线程取到各自的值
		demoIsolation();
		System.out.println("-----");
		//2. 初始值 withInitial
		demoWithInitial();
		System.out.println("-----");
		//3. remove 清理
		demoRemove();
		System.out.println("-----");
		//4. 弱引用 key 的模拟：key 被 GC 后变 null，value 仍在
		demoWeakKey();
	}

	static ThreadLocal<String> tl = new ThreadLocal<>();

	static void demoIsolation() throws Exception {
		tl.set("主线程的值");
		Thread t = new Thread(() -> {
			tl.set("子线程的值");
			System.out.println("子线程 get=" + tl.get());
			tl.remove();
		});
		t.start(); t.join();
		System.out.println("主线程 get=" + tl.get() + " (不受子线程影响)");
		tl.remove();
	}

	static void demoWithInitial() {
		ThreadLocal<Integer> counter = ThreadLocal.withInitial(() -> 0);
		System.out.println("初始值=" + counter.get());
		counter.set(5);
		System.out.println("set 后=" + counter.get());
		counter.remove();
		System.out.println("remove 后重新取初始值=" + counter.get());
		counter.remove();
	}

	static void demoRemove() {
		ThreadLocal<byte[]> big = new ThreadLocal<>();
		big.set(new byte[1024]);
		System.out.println("set 后 get 非 null=" + (big.get() != null));
		big.remove();
		System.out.println("remove 后 get=" + big.get() + " (避免线程池里 value 堆积)");
	}

	static void demoWeakKey() {
		//构造：强引用 key + Entry(弱引用包住 key) + value
		Object key = new Object();
		Entry e = new Entry(key, "大对象value");
		System.out.println("GC 前: key=" + e.get() + " value=" + e.value);
		key = null;   // 去掉强引用
		System.gc();
		Thread.yield();
		System.out.println("GC 后: key=" + e.get() + " (null=被回收) value仍=" + e.value
			+ " → value 强引用仍在, 若不 remove 会泄漏");
	}
}
