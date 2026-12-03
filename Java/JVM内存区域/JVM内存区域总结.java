//JVM 内存区域的练习，堆/栈配置参数与各类 OOM 现象
//2026.12.01

import java.util.ArrayList;
import java.util.List;

public class JVM内存区域总结 {
	public static void main(String[] args) throws Exception {
		// 各区域配置参数：命令行传 -Xms64m -Xmx64m -Xss512k -XX:MaxDirectMemorySize=64m
		System.out.println("堆初始 Xms:" + toMB(Runtime.getRuntime().totalMemory()));
		System.out.println("堆最大 Xmx:" + toMB(Runtime.getRuntime().maxMemory()));
		System.out.println("可用处理器:" + Runtime.getRuntime().availableProcessors());

		// 栈上的引用指向堆上的对象：obj 是局部变量，对象实体在堆
		Object obj = new Object();
		System.out.println("对象 hashCode:" + Integer.toHexString(obj.hashCode()));

		// 字符串常量池：字面量与 intern 返回同一对象引用
		String a = "hello";
		String b = new String("hello");
		System.out.println("字面量与 new 的引用相同:" + (a == b));
		System.out.println("new 后 intern 与字面量相同:" + (b.intern() == a));

		// 方法区 Metaspace：类信息加载后常驻，反射/代理动态生成类会占用
		System.out.println("当前类加载器:" + JVM内存区域总结.class.getClassLoader());

		// StackOverflowError：递归无终止，栈帧不断压栈
		try {
			递归(1);
		} catch (StackOverflowError e) {
			System.out.println("递归过深: StackOverflowError");
		}

		// Java heap space OOM：持续持有对象引用导致 GC 无法回收
		// 演示需要 -Xmx16m 运行：取消下面注释可以看到
		// List<byte[]> 撑爆堆
		// List<byte[]> list = new ArrayList<>();
		// while (true) { list.add(new byte[1024 * 1024]); }
	}

	static void 递归(int n) { 递归(n + 1); }

	static String toMB(long bytes) { return (bytes / 1024 / 1024) + "MB"; }
}
