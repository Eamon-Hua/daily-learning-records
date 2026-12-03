//垃圾回收的练习，引用类型、System.gc、对象存活判断的观察
//2026.12.01

import java.lang.ref.PhantomReference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;

public class 垃圾回收总结 {
	public static void main(String[] args) throws Exception {
		// 强引用：GC 不会回收，即使内存不足也抛 OOM
		Object 强 = new Object();
		System.out.println("强引用:" + 强.getClass().getSimpleName());

		// 软引用：内存不足时被回收，适合缓存
		SoftReference<byte[]> 软 = new SoftReference<>(new byte[1024]);
		System.out.println("软引用 get:" + (软.get() != null));

		// 弱引用：下一次 GC 就回收
		WeakReference<Object> 弱 = new WeakReference<>(new Object());
		System.out.println("弱引用 GC 前:" + (弱.get() != null));
		System.gc();
		Thread.sleep(100);
		System.out.println("弱引用 GC 后:" + (弱.get() != null));

		// 虚引用：拿不到对象，只用来收回收通知
		ReferenceQueue<Object> 队列 = new ReferenceQueue<>();
		Object 被引用对象 = new Object();
		PhantomReference<Object> 虚 = new PhantomReference<>(被引用对象, 队列);
		System.out.println("虚引用 get:" + 虚.get()); // 永远 null
		被引用对象 = null;
		System.gc();
		Thread.sleep(100);
		System.out.println("虚引用回收通知:" + (队列.poll() == 虚));

		// 运行时查看 GC 收集器名称与堆信息
		System.out.println("堆总大小(MB):" + Runtime.getRuntime().totalMemory() / 1024 / 1024);
		System.out.println("堆最大(MB):" + Runtime.getRuntime().maxMemory() / 1024 / 1024);
		for (java.lang.management.GarbageCollectorMXBean bean :
			java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) {
			System.out.println("GC 收集器:" + bean.getName() + " 次数:" + bean.getCollectionCount());
		}

		// finalize 已废弃，不演示；对象复用 equals 判断逻辑与 GC 无关
		String a = new String("abc");
		String b = new String("abc");
		System.out.println("equals 相等:" + a.equals(b) + " 引用相同:" + (a == b));
	}
}
