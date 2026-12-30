//Java 新特性演进练习：record、sealed、switch 表达式、文本块与虚拟线程
//2026.12.30

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Java新特性演进总结 {
	record LabResult(String item, double value, String unit) {
		LabResult {
			if (value < 0) throw new IllegalArgumentException("结果值不能为负");
		}
	}

	sealed interface ResultStatus permits Normal, Abnormal {
		String code();
	}
	record Normal(String code) implements ResultStatus {}
	record Abnormal(String code, String reason) implements ResultStatus {}

	static String describe(ResultStatus status) {
		return switch (status) {
			case Normal n -> "正常: " + n.code();
			case Abnormal a -> "异常: " + a.code() + " 原因=" + a.reason();
		};
	}

	public static void main(String[] args) throws Exception {
		LabResult r = new LabResult("血常规-WBC", 6.8, "10^9/L");
		System.out.println("record: " + r + " item=" + r.item());

		System.out.println(describe(new Normal("N")));
		System.out.println(describe(new Abnormal("H", "超参考范围")));

		String sql = """
			SELECT item, value, unit
			FROM lab_result
			WHERE sample_id = 1001
			""";
		System.out.println("文本块 SQL:\n" + sql.strip());

		List<Integer> nums = List.of(3, 1, 2).stream().sorted().toList();
		System.out.println("不可变集合: " + nums + " first=" + nums.getFirst() + " last=" + nums.getLast());

		int tasks = 200;
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			CountDownLatch latch = new CountDownLatch(tasks);
			AtomicInteger sum = new AtomicInteger();
			for (int i = 0; i < tasks; i++) {
				executor.submit(() -> {
					try { Thread.sleep(10); } catch (InterruptedException ignored) {}
					sum.incrementAndGet();
					latch.countDown();
				});
			}
			latch.await();
			System.out.println("虚拟线程完成任务数=" + sum.get());
		}
	}
}
