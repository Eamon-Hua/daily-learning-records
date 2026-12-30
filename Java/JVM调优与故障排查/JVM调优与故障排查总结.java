//JVM 调优与故障排查练习：内存信息读取与基于 ThreadMXBean 的死锁检测
//2026.12.25

import java.lang.management.*;
import java.util.*;

public class JVM调优与故障排查总结 {
	public static void main(String[] args) throws Exception {
		Runtime rt = Runtime.getRuntime();
		System.out.println("=== JVM 内存摘要 ===");
		System.out.println("maxHeapMB=" + rt.maxMemory() / 1024 / 1024
			+ " totalHeapMB=" + rt.totalMemory() / 1024 / 1024
			+ " freeHeapMB=" + rt.freeMemory() / 1024 / 1024);

		System.out.println("\n=== GC 收集器 ===");
		for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
			System.out.println(gc.getName() + " collections=" + gc.getCollectionCount()
				+ " timeMs=" + gc.getCollectionTime());
		}

		System.out.println("\n=== 线程与死锁检测 ===");
		ThreadMXBean bean = ManagementFactory.getThreadMXBean();
		System.out.println("threadCount=" + bean.getThreadCount() + " peak=" + bean.getPeakThreadCount());

		Object lockA = new Object(), lockB = new Object();
		Thread t1 = new Thread(() -> {
			synchronized (lockA) {
				try { Thread.sleep(50); } catch (InterruptedException ignored) {}
				synchronized (lockB) { }
			}
		}, "deadlock-A");
		t1.setDaemon(true);
		Thread t2 = new Thread(() -> {
			synchronized (lockB) {
				try { Thread.sleep(50); } catch (InterruptedException ignored) {}
				synchronized (lockA) { }
			}
		}, "deadlock-B");
		t2.setDaemon(true);
		t1.start(); t2.start();
		Thread.sleep(200);

		long[] deadlocked = bean.findDeadlockedThreads();
		if (deadlocked == null) deadlocked = bean.findMonitorDeadlockedThreads();
		System.out.println("死锁线程数=" + (deadlocked == null ? 0 : deadlocked.length));
		if (deadlocked != null) {
			for (ThreadInfo info : bean.getThreadInfo(deadlocked)) {
				System.out.println("  " + info.getThreadName() + " 等待锁=" + info.getLockName()
					+ " 持有者=" + info.getLockOwnerName());
			}
		}
		t1.interrupt(); t2.interrupt();
	}
}
