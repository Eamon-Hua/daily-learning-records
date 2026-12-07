//单例模式的练习，饿汉/懒汉/DCL/静态内部类/枚举五种写法与并发验证
//2026.12.03

import java.lang.reflect.Constructor;

public class 单例模式总结 {
	public static void main(String[] args) throws Exception {
		//饿汉式：类加载即创建
		System.out.println("饿汉式同一实例:" + (饿汉式.getInstance() == 饿汉式.getInstance()));

		//懒汉式：单线程正常
		System.out.println("懒汉式同一实例:" + (懒汉式.getInstance() == 懒汉式.getInstance()));

		//DCL：多线程并发取实例，验证唯一性
		Dcl单例[] 结果 = new Dcl单例[20];
		Thread[] 线程 = new Thread[20];
		for (int i = 0; i < 20; i++) {
			final int n = i;
			线程[i] = new Thread(() -> 结果[n] = Dcl单例.getInstance());
			线程[i].start();
		}
		for (Thread t : 线程) t.join();
		boolean 全相同 = true;
		for (Dcl单例 s : 结果) if (s != 结果[0]) 全相同 = false;
		System.out.println("DCL 20 线程取到同一实例:" + 全相同);

		//静态内部类
		System.out.println("静态内部类同一实例:"
			+ (静态内部类单例.getInstance() == 静态内部类单例.getInstance()));

		//枚举单例
		System.out.println("枚举同一实例:" + (枚举单例.INSTANCE == 枚举单例.INSTANCE));

		//反射破坏普通单例：私有构造器 setAccessible 后能创建第二个实例
		Constructor<Dcl单例> c = Dcl单例.class.getDeclaredConstructor();
		c.setAccessible(true);
		Dcl单例 反射实例 = c.newInstance();
		System.out.println("反射创建的是新实例:" + (反射实例 != Dcl单例.getInstance()));

		//反射无法破坏枚举单例：枚举构造器真实签名是 (String name, int ordinal)
		try {
			Constructor<枚举单例> ec = 枚举单例.class.getDeclaredConstructor(String.class, int.class);
			ec.setAccessible(true);
			ec.newInstance("INSTANCE", 0);
		} catch (Exception e) {
			System.out.println("枚举反射破坏失败:" + e.getClass().getSimpleName() + " " + e.getMessage());
		}
	}
}

//1. 饿汉式
class 饿汉式 {
	private static final 饿汉式 INSTANCE = new 饿汉式();
	private 饿汉式() {}
	public static 饿汉式 getInstance() { return INSTANCE; }
}

//2. 懒汉式（线程不安全，仅演示）
class 懒汉式 {
	private static 懒汉式 instance;
	private 懒汉式() {}
	public static 懒汉式 getInstance() {
		if (instance == null) instance = new 懒汉式();
		return instance;
	}
}

//3. 双重检查 DCL
class Dcl单例 {
	private static volatile Dcl单例 instance;
	private Dcl单例() {}
	public static Dcl单例 getInstance() {
		if (instance == null) {
			synchronized (Dcl单例.class) {
				if (instance == null) instance = new Dcl单例();
			}
		}
		return instance;
	}
}

//4. 静态内部类
class 静态内部类单例 {
	private 静态内部类单例() {}
	private static class Holder {
		static final 静态内部类单例 INSTANCE = new 静态内部类单例();
	}
	public static 静态内部类单例 getInstance() { return Holder.INSTANCE; }
}

//5. 枚举
enum 枚举单例 {
	INSTANCE;
	public void doSomething() { System.out.println("枚举单例方法"); }
}
