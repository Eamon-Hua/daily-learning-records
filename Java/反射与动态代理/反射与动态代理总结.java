//反射与动态代理的练习：反射 API、JDK 动态代理、CGLIB 继承式代理的模拟
//2026.12.10

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class 反射与动态代理总结 {
	public static void main(String[] args) throws Exception {
		demoReflection();
		System.out.println("-----");
		demoJdkProxy();
		System.out.println("-----");
		demoCglibStyle();
	}

	//1. 反射：获取 Class、私有构造器/方法/字段
	static void demoReflection() throws Exception {
		Class<?> c = Class.forName("用户类");
		System.out.println("类名=" + c.getName());

		Constructor<?> ctor = c.getDeclaredConstructor(String.class, int.class);
		ctor.setAccessible(true);
		Object obj = ctor.newInstance("张三", 20);

		Method m = c.getDeclaredMethod("say", String.class);
		m.setAccessible(true);
		System.out.println("反射调方法: " + m.invoke(obj, "hello"));

		Field f = c.getDeclaredField("name");
		f.setAccessible(true);
		f.set(obj, "李四");
		System.out.println("反射改字段后: " + f.get(obj));
	}

	//2. JDK 动态代理：基于接口，InvocationHandler 统一增强
	static void demoJdkProxy() {
		用户服务 real = new 用户服务impl();
		用户服务 proxy = (用户服务) Proxy.newProxyInstance(
			用户服务.class.getClassLoader(),
			new Class<?>[]{用户服务.class},
			new InvocationHandler() {
				public Object invoke(Object p, Method method, Object[] args) throws Throwable {
					System.out.println("JDK代理前置: " + method.getName());
					Object r = method.invoke(real, args);   // 反射调用真实对象
					System.out.println("JDK代理后置");
					return r;
				}
			});
		System.out.println("结果=" + proxy.查询("1"));
		System.out.println("代理类是接口类型=" + (proxy instanceof 用户服务));
	}

	//3. CGLIB 思想模拟：生成子类重写方法插入增强（无需接口，不能重写 final）
	static void demoCglibStyle() {
		订单服务 subclass = new 订单服务子类();   // 模拟运行时生成的子类
		System.out.println("CGLIB式子类调用: " + subclass.下单());
		System.out.println("CGLIB 基于继承, 无需接口; final 类/方法无法代理");
	}
}

//===== 被反射操作的类 =====
class 用户类 {
	private String name;
	private int age;
	public 用户类(String name, int age) { this.name = name; this.age = age; }
	private String say(String msg) { return name + " says " + msg + ", age=" + age; }
}

//===== JDK 代理：目标必须实现接口 =====
interface 用户服务 { String 查询(String id); }
class 用户服务impl implements 用户服务 {
	public String 查询(String id) { return "用户" + id; }
}

//===== CGLIB 思想：父类 + 生成子类重写（模拟，真正的 CGLIB 用 ASM 运行时生成字节码） =====
class 订单服务 { public String 下单() { return "下单成功"; } }
class 订单服务子类 extends 订单服务 {
	@Override public String 下单() {
		System.out.println("CGLIB式前置增强");
		String r = super.下单();
		System.out.println("CGLIB式后置增强");
		return r;
	}
}
