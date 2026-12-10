//Java 知识体系梳理的练习：用树形结构输出知识大纲，复盘各模块
//2026.12.04

import java.util.ArrayList;
import java.util.List;

public class Java知识体系梳理总结 {
	//节点：标题 + 子节点
	static class Node {
		String title;
		List<Node> children = new ArrayList<>();
		Node(String title) { this.title = title; }
		Node add(String child) { children.add(new Node(child)); return this; }
	}

	//按层级缩进打印
	static void print(Node node, int depth) {
		String indent = "  ".repeat(depth);
		System.out.println(indent + (depth == 0 ? "[" : "└ ") + node.title);
		for (Node c : node.children) print(c, depth + 1);
	}

	public static void main(String[] args) {
		Node root = new Node("Java 知识体系");

		Node basic = new Node("一、语法基础").add("运算符").add("变量与数据类型").add("流程控制").add("数组");
		Node oop = new Node("二、面向对象").add("封装").add("继承").add("多态").add("抽象类与接口")
			.add("Object类").add("static/final");
		Node common = new Node("三、常用类与异常").add("String/StringBuilder").add("包装类").add("日期时间")
			.add("异常体系 try-catch-finally");
		Node collection = new Node("四、集合").add("List/Set/Queue").add("HashMap底层").add("泛型")
			.add("Iterator").add("Stream");
		Node io = new Node("五、IO与网络").add("字节流/字符流").add("缓冲流").add("序列化").add("TCP/UDP/HTTP");
		Node concurrent = new Node("六、多线程与并发").add("线程创建与生命周期").add("synchronized/volatile")
			.add("线程池").add("CAS与原子类").add("ThreadLocal").add("AQS").add("阻塞队列");
		Node jvm = new Node("七、JVM与新特性").add("内存区域").add("垃圾回收").add("类加载/双亲委派")
			.add("Lambda/Optional");
		Node project = new Node("八、数据库与工程化").add("JDBC").add("MySQL").add("日志框架")
			.add("JUnit").add("设计模式");

		root.children.add(basic);
		root.children.add(oop);
		root.children.add(common);
		root.children.add(collection);
		root.children.add(io);
		root.children.add(concurrent);
		root.children.add(jvm);
		root.children.add(project);

		print(root, 0);

		int total = 0;
		for (Node n : root.children) total += 1 + n.children.size();
		System.out.println("\n一级模块: " + root.children.size() + " 个, 知识点合计: " + total + " 项");
	}
}
