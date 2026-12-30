//Java 系统设计冲刺练习：秒杀入口的限流、LRU 缓存、分段库存与幂等去重模拟
//2026.12.31

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Java系统设计冲刺总结 {
	// 令牌桶限流
	static class TokenBucket {
		final double capacity, rate;
		double tokens;
		long lastNanos;
		TokenBucket(double capacity, double rate) {
			this.capacity = capacity; this.rate = rate; this.tokens = capacity; this.lastNanos = System.nanoTime();
		}
		synchronized boolean allow() {
			long now = System.nanoTime();
			tokens = Math.min(capacity, tokens + (now - lastNanos) / 1_000_000_000.0 * rate);
			lastNanos = now;
			if (tokens < 1.0) return false;
			tokens -= 1.0;
			return true;
		}
	}

	// 固定容量 LRU 缓存
	static class LruCache<K, V> extends LinkedHashMap<K, V> {
		final int max;
		LruCache(int max) { super(max, 0.75f, true); this.max = max; }
		@Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest) { return size() > max; }
	}

	// 分段库存：把热点行拆成 N 段，降低单行锁竞争
	static class SegmentedStock {
		final int[] segments;
		SegmentedStock(int segmentCount, int perSegment) { segments = new int[segmentCount]; Arrays.fill(segments, perSegment); }
		synchronized boolean deduct(int userHash) {
			int idx = Math.floorMod(userHash, segments.length);
			if (segments[idx] <= 0) return false;
			segments[idx]--;
			return true;
		}
		int total() { int sum = 0; for (int s : segments) sum += s; return sum; }
	}

	public static void main(String[] args) throws Exception {
		TokenBucket limiter = new TokenBucket(20, 50);
		LruCache<Long, String> cache = new LruCache<>(3);
		SegmentedStock stock = new SegmentedStock(4, 25);
		Set<String> idempotentKeys = ConcurrentHashMap.newKeySet();

		int requests = 200;
		AtomicInteger ok = new AtomicInteger(), limited = new AtomicInteger(), soldout = new AtomicInteger(), dup = new AtomicInteger();
		ExecutorService pool = Executors.newFixedThreadPool(8);
		CountDownLatch latch = new CountDownLatch(requests);
		for (int i = 0; i < requests; i++) {
			final long userId = i % 60;
			final String reqId = "REQ-" + userId + "-" + (i / 60);
			pool.submit(() -> {
				if (!limiter.allow()) limited.incrementAndGet();
				else if (!idempotentKeys.add(reqId)) dup.incrementAndGet();
				else if (!cache.containsKey(userId)) {
					if (stock.deduct((int) userId)) { cache.put(userId, "已下单"); ok.incrementAndGet(); }
					else soldout.incrementAndGet();
				} else dup.incrementAndGet();
				latch.countDown();
			});
		}
		latch.await();
		pool.shutdown();
		System.out.println("请求=" + requests + " 成功=" + ok.get() + " 限流=" + limited.get()
			+ " 幂等拦截=" + dup.get() + " 库存不足=" + soldout.get() + " 剩余库存=" + stock.total());
	}
}
