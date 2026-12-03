//类加载机制的练习，类加载器层级、Class 对象获取、初始化时机
//2026.12.01

public class 类加载机制总结 {
	public static void main(String[] args) throws Exception {
		// 三种获取 Class 对象的方式，同一个类拿到同一份
		ClassLoader cl = 类加载机制总结.class.getClassLoader();
		Class<?> c1 = 类加载机制总结.class;
		Class<?> c2 = Class.forName("类加载机制总结");
		System.out.println("类名:" + c1.getName());
		System.out.println("同一 Class 对象:" + (c1 == c2));

		// 类加载器层级：应用 -> 平台 -> 启动（Bootstrap 是 null）
		int i = 1;
		for (ClassLoader cur = cl; cur != null; cur = cur.getParent()) {
			System.out.println("第" + i + "层加载器:" + cur.getClass().getName());
			i++;
		}
		System.out.println("String 的加载器:" + String.class.getClassLoader()); // null = Bootstrap

		// 委派：java.lang.String 由 Bootstrap 加载，自定义同名类不会被加载
		System.out.println("String 的类加载器为 null:" + (String.class.getClassLoader() == null));

		// 静态初始化顺序：静态变量声明顺序决定赋值顺序，静态块按出现顺序执行
		静态初始化演示.show();

		// Class.forName 默认触发初始化，指定 false 不触发
		Class<?> c3 = Class.forName("初始化演示", false, cl);
		System.out.println("forName(false) 未触发初始化:" + c3.getName());
		Class.forName("初始化演示");
		System.out.println("forName() 触发初始化完成");
	}
}

class 静态初始化演示 {
	static int a = 1;
	static {
		System.out.println("静态块1, a=" + a);
		a = 2;
	}
	static {
		System.out.println("静态块2, a=" + a);
	}
	static void show() { System.out.println("最终 a=" + a); }
}

class 初始化演示 {
	static { System.out.println("初始化演示: static 块执行"); }
}
