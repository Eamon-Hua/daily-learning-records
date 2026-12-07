//工厂方法与代理模式的练习，简单工厂、静态代理、JDK 动态代理
//2026.12.03

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class 工厂方法与代理模式总结 {
	public static void main(String[] args) {
		//简单工厂：根据参数创建不同产品，调用方只依赖接口
		Product a = SimpleFactory.create("A");
		Product b = SimpleFactory.create("B");
		a.use();
		b.use();
		try { SimpleFactory.create("X"); }
		catch (IllegalArgumentException e) { System.out.println("未知类型:" + e.getMessage()); }

		//静态代理：手写代理类，前置后置加逻辑
		System.out.println("--- 静态代理 ---");
		Service 静态 = new ProxyService();
		静态.doWork();

		//JDK 动态代理：运行时生成代理对象，InvocationHandler 统一处理增强逻辑
		System.out.println("--- JDK 动态代理 ---");
		Service 目标 = new RealService();
		Service 动态 = (Service) Proxy.newProxyInstance(
			Service.class.getClassLoader(),
			new Class<?>[]{Service.class},
			new LogHandler(目标)
		);
		动态.doWork();
		System.out.println("代理类:" + 动态.getClass().getName());
	}
}

//===== 简单工厂 =====
interface Product { void use(); }
class AProduct implements Product { public void use() { System.out.println("产品A"); } }
class BProduct implements Product { public void use() { System.out.println("产品B"); } }
class SimpleFactory {
	public static Product create(String type) {
		return switch (type) {
			case "A" -> new AProduct();
			case "B" -> new BProduct();
			default -> throw new IllegalArgumentException("未知类型: " + type);
		};
	}
}

//===== 静态代理 & JDK 动态代理共用的接口与实现 =====
interface Service { void doWork(); }
class RealService implements Service {
	public void doWork() { System.out.println("业务方法执行"); }
}

//静态代理：手工写代理类
class ProxyService implements Service {
	private final Service target = new RealService();
	public void doWork() {
		System.out.println("前置: 静态代理");
		target.doWork();
		System.out.println("后置: 静态代理");
	}
}

//动态代理的处理器：所有代理方法调用都走 invoke
class LogHandler implements InvocationHandler {
	private final Object target;
	LogHandler(Object target) { this.target = target; }
	@Override
	public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
		System.out.println("前置: " + method.getName());
		Object result = method.invoke(target, args);
		System.out.println("后置: " + method.getName());
		return result;
	}
}
