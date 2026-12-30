//分布式 ID 生成练习：Snowflake 实现、时钟回拨检测与数据库号段预取模拟
//2026.12.23

import java.util.*;
import java.util.concurrent.*;

public class 分布式ID生成总结 {
	static class Snowflake {
		static final long EPOCH = 1704067200000L; // 2024-01-01
		static final long WORKER_BITS = 5, SEQ_BITS = 12;
		static final long MAX_WORKER = (1L << WORKER_BITS) - 1;
		static final long SEQ_MASK = (1L << SEQ_BITS) - 1;
		long workerId;
		long lastTimestamp = -1L;
		long sequence = 0L;
		Snowflake(long workerId) {
			if (workerId < 0 || workerId > MAX_WORKER) throw new IllegalArgumentException("workerId 越界");
			this.workerId = workerId;
		}
		synchronized long nextId() {
			long now = System.currentTimeMillis();
			if (now < lastTimestamp) {
				long offset = lastTimestamp - now;
				if (offset <= 5) {
					do { now = System.currentTimeMillis(); } while (now < lastTimestamp);
				} else {
					throw new IllegalStateException("时钟回拨 " + offset + "ms，拒绝发号");
				}
			}
			if (now == lastTimestamp) {
				sequence = (sequence + 1) & SEQ_MASK;
				if (sequence == 0) {
					do { now = System.currentTimeMillis(); } while (now <= lastTimestamp);
				}
			} else {
				sequence = 0L;
			}
			lastTimestamp = now;
			return ((now - EPOCH) << (WORKER_BITS + SEQ_BITS))
				| (workerId << SEQ_BITS)
				| sequence;
		}
	}

	static class Segment {
		long current, end;
		final int step;
		int version;
		Segment(int step) { this.step = step; }
		synchronized long nextId() {
			if (current >= end) load();
			return ++current;
		}
		// 模拟一次数据库号段领取：max_id += step, version += 1
		void load() {
			version++;
			current = (long) version * step;
			end = current + step;
			System.out.println("[号段领取] version=" + version + " range=(" + current + "," + end + "]");
		}
	}

	public static void main(String[] args) throws Exception {
		Snowflake sf = new Snowflake(7);
		Set<Long> ids = ConcurrentHashMap.newKeySet();
		ExecutorService pool = Executors.newFixedThreadPool(4);
		CountDownLatch latch = new CountDownLatch(4);
		for (int t = 0; t < 4; t++) {
			pool.submit(() -> {
				for (int i = 0; i < 2000; i++) ids.add(sf.nextId());
				latch.countDown();
			});
		}
		latch.await();
		pool.shutdown();
		System.out.println("Snowflake 生成 8000 次，唯一数=" + ids.size());
		List<Long> sorted = new ArrayList<>(ids);
		Collections.sort(sorted);
		System.out.println("示例 ID: " + sorted.get(0) + ", " + sorted.get(1) + ", " + sorted.get(sorted.size()-1));
		System.out.println("解析 workerId: " + ((sorted.get(0) >> 12) & 31));

		Segment seg = new Segment(100);
		long first = seg.nextId();
		System.out.println("号段首个 ID=" + first);
		for (int i = 1; i < 100; i++) seg.nextId();
		System.out.println("号段跨段后 ID=" + seg.nextId());
	}
}
