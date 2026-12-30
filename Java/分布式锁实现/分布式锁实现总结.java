//分布式锁实现练习：带租约、token 校验释放与可重入计数的锁模拟
//2026.12.24

import java.util.*;
import java.util.concurrent.*;

public class 分布式锁实现总结 {
	static class DistributedLock {
		static class Entry { String ownerToken; long expireAt; int reentrant; Entry(String ownerToken, long expireAt, int reentrant) { this.ownerToken=ownerToken; this.expireAt=expireAt; this.reentrant=reentrant; } }
		final Map<String, Entry> locks = new ConcurrentHashMap<>();
		final long leaseMs;

		DistributedLock(long leaseMs) { this.leaseMs = leaseMs; }

		// 对应 Redis SET key token NX PX leaseMs
		synchronized String tryLock(String key, String token) {
			Entry e = locks.get(key);
			long now = System.currentTimeMillis();
			if (e != null && e.expireAt > now) {
				if (e.ownerToken.equals(token)) { e.reentrant++; return "重入成功 count=" + e.reentrant; }
				return "加锁失败（被占用）";
			}
			locks.put(key, new Entry(token, now + leaseMs, 1));
			return "加锁成功 token=" + token;
		}

		// 对应 Lua: if GET(key)==token then DEL(key)
		synchronized boolean unlock(String key, String token) {
			Entry e = locks.get(key);
			if (e == null || !e.ownerToken.equals(token)) return false;
			if (--e.reentrant > 0) return true;
			locks.remove(key);
			return true;
		}

		// 对应看门狗续期
		synchronized boolean renew(String key, String token) {
			Entry e = locks.get(key);
			if (e == null || !e.ownerToken.equals(token) || e.expireAt <= System.currentTimeMillis()) return false;
			e.expireAt = System.currentTimeMillis() + leaseMs;
			return true;
		}
	}

	public static void main(String[] args) throws Exception {
		DistributedLock lock = new DistributedLock(5000);
		String tokenA = UUID.randomUUID().toString();
		String tokenB = UUID.randomUUID().toString();

		System.out.println("A: " + lock.tryLock("order:1001", tokenA));
		System.out.println("A: " + lock.tryLock("order:1001", tokenA));
		System.out.println("B: " + lock.tryLock("order:1001", tokenB));
		System.out.println("A 续期: " + lock.renew("order:1001", tokenA));
		System.out.println("B 用自己 token 释放: " + lock.unlock("order:1001", tokenB) + "（应拒绝，防误删）");
		System.out.println("A 释放重入一次: " + lock.unlock("order:1001", tokenA) + " 仍持有=" + lock.locks.containsKey("order:1001"));
		System.out.println("A 释放最后一层: " + lock.unlock("order:1001", tokenA) + " 仍持有=" + lock.locks.containsKey("order:1001"));
		System.out.println("B: " + lock.tryLock("order:1001", tokenB));
	}
}
