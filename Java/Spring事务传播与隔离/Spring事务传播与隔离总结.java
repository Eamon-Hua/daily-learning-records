//Spring 事务传播与隔离练习：用 ThreadLocal 模拟事务上下文、挂起恢复与传播决策
//2026.12.21

import java.util.*;

public class Spring事务传播与隔离总结 {
	enum Propagation { REQUIRED, REQUIRES_NEW, NESTED, SUPPORTS, MANDATORY, NOT_SUPPORTED, NEVER }
	enum Isolation { DEFAULT, READ_UNCOMMITTED, READ_COMMITTED, REPEATABLE_READ, SERIALIZABLE }

	static class TxContext {
		String id;
		Isolation isolation;
		int savepoint;
		TxContext(String id, Isolation isolation) { this.id = id; this.isolation = isolation; }
	}

	static final ThreadLocal<TxContext> HOLDER = new ThreadLocal<>();
	static int seq = 0;
	static int savepointSeq = 0;
	static final List<String> LOG = new ArrayList<>();

	static TxContext begin(Isolation isolation) {
		TxContext ctx = new TxContext("TX-" + (++seq), isolation == Isolation.DEFAULT ? Isolation.REPEATABLE_READ : isolation);
		HOLDER.set(ctx);
		LOG.add("新建 " + ctx.id + " 隔离级别=" + ctx.isolation);
		return ctx;
	}

	static void commitOrRollback(TxContext ctx, boolean rollback) {
		LOG.add((rollback ? "回滚 " : "提交 ") + ctx.id);
	}

	// 返回本次执行实际使用的事务上下文；null 表示以非事务执行
	static TxContext enter(Propagation propagation, Isolation isolation) {
		TxContext current = HOLDER.get();
		switch (propagation) {
			case REQUIRED:
				if (current == null) return begin(isolation);
				LOG.add("加入 " + current.id);
				return current;
			case SUPPORTS:
				LOG.add(current == null ? "非事务执行" : "加入 " + current.id);
				return current;
			case MANDATORY:
				if (current == null) throw new IllegalStateException("MANDATORY 要求已有事务");
				LOG.add("加入 " + current.id);
				return current;
			case REQUIRES_NEW:
				TxContext suspended = current;
				if (suspended != null) LOG.add("挂起 " + suspended.id);
				TxContext fresh = begin(isolation);
				commitOrRollback(fresh, false);
				HOLDER.set(suspended);
				if (suspended != null) LOG.add("恢复 " + suspended.id);
				return null;
			case NOT_SUPPORTED:
				if (current != null) { LOG.add("挂起 " + current.id); HOLDER.remove(); }
				LOG.add("非事务执行");
				return current;
			case NEVER:
				if (current != null) throw new IllegalStateException("NEVER 要求无事务环境");
				LOG.add("非事务执行");
				return null;
			case NESTED:
				if (current == null) return begin(isolation);
				current.savepoint = ++savepointSeq;
				LOG.add("创建保存点 SP-" + current.savepoint + " 属于 " + current.id);
				return current;
			default:
				throw new IllegalArgumentException("未知传播行为");
		}
	}

	public static void main(String[] args) {
		System.out.println("=== REQUIRED + REQUIRES_NEW：内层提交不受外层回滚影响 ===");
		TxContext outer = enter(Propagation.REQUIRED, Isolation.REPEATABLE_READ);
		enter(Propagation.REQUIRES_NEW, Isolation.READ_COMMITTED);
		commitOrRollback(outer, true);
		HOLDER.remove();
		LOG.forEach(System.out::println);

		LOG.clear();
		System.out.println("\n=== NESTED：外层回滚连带撤销保存点 ===");
		TxContext outer2 = enter(Propagation.REQUIRED, Isolation.REPEATABLE_READ);
		enter(Propagation.NESTED, Isolation.DEFAULT);
		LOG.add("回滚到 SP-" + outer2.savepoint);
		commitOrRollback(outer2, true);
		HOLDER.remove();
		LOG.forEach(System.out::println);

		LOG.clear();
		System.out.println("\n=== 无事务环境下的 MANDATORY / NEVER ===");
		try { enter(Propagation.MANDATORY, Isolation.DEFAULT); }
		catch (IllegalStateException e) { System.out.println("MANDATORY: " + e.getMessage()); }
		enter(Propagation.NEVER, Isolation.DEFAULT);
	}
}
