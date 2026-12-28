//Java 求职准备练习：用无依赖方式组织知识点清单、STAR 项目条目与追问链路索引
//2026.12.18

import java.util.*;

public class Java求职准备总结 {
	static class Question {
		String category; List<String> points;
		Question(String category, String... points) { this.category=category; this.points=List.of(points); }
	}

	static void printStar(String title, String s, String t, String a, String r) {
		System.out.println("项目: " + title);
		System.out.println("  S(背景): " + s);
		System.out.println("  T(职责): " + t);
		System.out.println("  A(动作): " + a);
		System.out.println("  R(结果): " + r);
	}

	public static void main(String[] args) {
		List<Question> bank = List.of(
			new Question("Java基础", "==与equals", "hashCode契约", "String常量池", "泛型擦除"),
			new Question("集合", "ArrayList扩容", "HashMap put/扩容/树化", "ConcurrentHashMap", "fail-fast"),
			new Question("JVM", "内存区域与OOM", "双亲委派", "GC Roots与三色标记", "G1/ZGC"),
			new Question("并发", "synchronized锁升级", "volatile与JMM", "CAS/ABA", "AQS", "线程池七参数"),
			new Question("IO/网络", "BIO/NIO/AIO", "Selector", "TCP握手挥手", "粘包拆包"),
			new Question("数据库", "B+Tree与索引失效", "MVCC与锁", "redo/undo/binlog", "EXPLAIN与慢SQL"),
			new Question("框架", "IOC循环依赖", "AOP代理", "@Transactional失效", "SpringBoot自动配置", "MyBatis缓存")
		);

		System.out.println("=== 面试知识点清单 ===");
		for (Question q : bank) {
			System.out.println("[" + q.category + "] " + String.join(" | ", q.points));
		}

		System.out.println("\n=== STAR 项目条目示例 ===");
		printStar("LIS 检验结果查询模块",
			"院内检验系统，结果表千万级，日查询量 20 万",
			"负责结果查询与录入接口设计与慢 SQL 治理",
			"建 (lab_dept, create_time) 联合索引，深分页改游标分页，录入与状态更新用 @Transactional 保证原子性",
			"查询接口 P95 1800ms -> 120ms，慢查询日志中相关 SQL 清零");

		System.out.println("\n=== 追问链路 ===");
		List<String> chain = List.of("HashMap树化阈值8", "为什么还要求数组长度>=64", "扩容为什么2倍", "ConcurrentHashMap锁桶头", "为什么放弃分段锁");
		System.out.println(String.join(" -> ", chain));
	}
}
