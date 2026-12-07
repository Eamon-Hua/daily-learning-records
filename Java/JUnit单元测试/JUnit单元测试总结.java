//JUnit 单元测试的练习：用自定义注解+反射模拟 @Test/@BeforeEach/断言的运行原理
//2026.12.03

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Arrays;

public class JUnit单元测试总结 {
	public static void main(String[] args) throws Exception {
		//运行器扫描 CalculatorTest 里带 @Test 的方法，逐个调用
		测试运行器.run(CalculatorTest.class);
	}
}

//===== 自定义注解：模拟 JUnit 的标记注解 =====
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface MyTest {}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface MyBeforeEach {}

//===== 自定义断言：失败抛 AssertionError，与 JUnit 一致 =====
class 断言 {
	static void assertEquals(Object 期望, Object 实际) {
		if (!期望.equals(实际))
			throw new AssertionError("期望:" + 期望 + " 实际:" + 实际);
	}
	static void assertTrue(boolean 条件) {
		if (!条件) throw new AssertionError("期望 true");
	}
}

//===== 测试运行器：注解 + 反射，JUnit 的核心原理 =====
class 测试运行器 {
	static void run(Class<?> 测试类) throws Exception {
		Method[] 所有方法 = 测试类.getDeclaredMethods();
		Method[] 前置方法 = Arrays.stream(所有方法)
			.filter(m -> m.isAnnotationPresent(MyBeforeEach.class)).toArray(Method[]::new);
		Method[] 测试方法 = Arrays.stream(所有方法)
			.filter(m -> m.isAnnotationPresent(MyTest.class)).toArray(Method[]::new);

		int 通过 = 0, 失败 = 0;
		for (Method 测试 : 测试方法) {
			Object 实例 = 测试类.getDeclaredConstructor().newInstance(); // 每个测试新实例
			try {
				for (Method 前置 : 前置方法) 前置.invoke(实例);           // @BeforeEach
				测试.invoke(实例);                                       // @Test
				System.out.println("[通过] " + 测试.getName());
				通过++;
			} catch (Exception e) {
				Throwable 原因 = e.getCause() == null ? e : e.getCause();
				System.out.println("[失败] " + 测试.getName() + " " + 原因.getMessage());
				失败++;
			}
		}
		System.out.println("结果: " + 通过 + " 通过, " + 失败 + " 失败");
	}
}

//===== 被测试的类 =====
class Calculator {
	int add(int a, int b) { return a + b; }
	int divide(int a, int b) { return a / b; }
}

//===== 测试用例 =====
class CalculatorTest {
	private Calculator calc;

	@MyBeforeEach
	void 初始化() { calc = new Calculator(); }   // 每个测试前拿到新对象

	@MyTest
	void 加法() { 断言.assertEquals(5, calc.add(2, 3)); }

	@MyTest
	void 减法场景用加法验证() { 断言.assertEquals(0, calc.add(2, -2)); }

	@MyTest
	void 除法() { 断言.assertEquals(2, calc.divide(4, 2)); }

	@MyTest
	void 故意失败的用例() { 断言.assertEquals(9, calc.add(2, 3)); }
}
