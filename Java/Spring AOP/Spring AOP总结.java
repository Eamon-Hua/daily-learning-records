//Spring AOP 的练习：用 JDK 动态代理模拟前置/后置/环绕通知与切点匹配的织入过程
//2026.12.11

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

// 注意：知识点名含空格，故类名用 SpringAOP总结 且不加 public（文件名与仓库目录约定保持一致）
class SpringAOP总结 {
	//业务接口（目标类实现接口 → Spring 用 JDK 代理）
	interface UserService {
		String 查询用户(String id);
		void 删除用户(String id);
	}
	static class UserServiceImpl implements UserService {
		public String 查询用户(String id) {
			try { Thread.sleep(30); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			return "用户" + id;
		}
		public void 删除用户(String id) { System.out.println("  删除用户 " + id); }
	}

	//模拟切面：切点匹配 + 通知
	static class 日志切面 implements InvocationHandler {
		private final Object target;
		日志切面(Object target) { this.target = target; }

		//切点：只匹配方法名以"查询"开头的（模拟 execution(* *.查询*(..))）
		boolean 匹配切点(Method m) { return m.getName().startsWith("查询"); }

		public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
			if (!匹配切点(method)) {
				return method.invoke(target, args);   // 不匹配切点，直接调用目标
			}
			//@Before
			System.out.println("@Before: " + method.getName() + " 参数=" + args[0]);
			long start = System.currentTimeMillis();
			Object result;
			try {
				result = method.invoke(target, args);  // @Around: proceed()
				//@AfterReturning
				System.out.println("@AfterReturning: 返回=" + result);
			} catch (Exception e) {
				//@AfterThrowing
				System.out.println("@AfterThrowing: " + e.getCause());
				throw e;
			} finally {
				//@After + 环绕耗时统计
				System.out.println("@After: 耗时=" + (System.currentTimeMillis()-start) + "ms");
			}
			return result;
		}
	}

	public static void main(String[] args) {
		UserService target = new UserServiceImpl();
		//织入：生成代理对象
		UserService proxy = (UserService) Proxy.newProxyInstance(
			UserService.class.getClassLoader(),
			new Class<?>[]{UserService.class},
			new 日志切面(target));

		System.out.println("=== 调用匹配切点的方法（有增强）===");
		System.out.println("结果=" + proxy.查询用户("1001"));
		System.out.println("=== 调用不匹配切点的方法（无增强）===");
		proxy.删除用户("1002");

		System.out.println("总结: 有接口→JDK代理; 无接口→CGLIB子类; 类内部this调用会绕过代理致切面失效");
	}
}
