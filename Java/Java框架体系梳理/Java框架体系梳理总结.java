//Java 框架体系梳理练习：用无依赖方式输出知识脉络树与模块依赖关系
//2026.12.18

import java.util.*;

public class Java框架体系梳理总结 {
	static class Node {
		String title; List<Node> children = new ArrayList<>();
		Node(String title) { this.title = title; }
		Node child(String title) { Node n = new Node(title); children.add(n); return n; }
	}

	static void printTree(Node n, String prefix, boolean last) {
		System.out.println(prefix + (last ? "└── " : "├── ") + n.title);
		String nextPrefix = prefix + (last ? "    " : "│   ");
		for (int i = 0; i < n.children.size(); i++) {
			printTree(n.children.get(i), nextPrefix, i == n.children.size() - 1);
		}
	}

	public static void main(String[] args) {
		Node root = new Node("Java 知识体系");
		Node base = root.child("语言基础");
		base.child("数据类型与运算符"); base.child("封装/继承/多态"); base.child("泛型与反射"); base.child("注解与Lambda"); base.child("异常");
		Node coll = root.child("集合");
		coll.child("List(ArrayList/LinkedList)"); coll.child("Set(HashSet/TreeSet)"); coll.child("Map(HashMap/ConcurrentHashMap)"); coll.child("Queue/BlockingQueue");
		Node jvm = root.child("JVM与并发");
		jvm.child("内存区域与类加载"); jvm.child("垃圾回收与GC"); jvm.child("JMM/synchronized/volatile"); jvm.child("AQS/CAS/并发工具"); jvm.child("线程池");
		Node io = root.child("IO与网络");
		io.child("IO流基础/进阶"); io.child("BIO/NIO/AIO"); io.child("Channel/Buffer/Selector"); io.child("TCP粘包拆包/HTTP");
		Node db = root.child("JDBC与持久层");
		db.child("DriverManager/PreparedStatement"); db.child("MyBatis动态SQL/resultMap"); db.child("一级/二级缓存");
		Node fw = root.child("Web与框架");
		fw.child("Spring IOC/AOP/事务"); fw.child("Spring MVC请求流程/RESTful"); fw.child("SpringBoot自动配置/Starter"); fw.child("SSM分层架构");
		Node eng = root.child("测试与工程化");
		eng.child("JUnit单元测试"); eng.child("SLF4J+Logback日志规范"); eng.child("Maven依赖管理");

		printTree(root, "", true);

		System.out.println("\n主线依赖链:");
		List<String> chain = List.of("Java基础", "集合/泛型/反射", "JDBC", "MyBatis", "Spring IOC", "Spring MVC", "SpringBoot", "SSM项目");
		System.out.println(String.join(" -> ", chain));
	}
}
