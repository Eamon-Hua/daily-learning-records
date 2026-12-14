//Spring 入门的练习：用无依赖的迷你 IOC 容器模拟 Bean 注册、字段注入、生命周期回调
//2026.12.11

import java.lang.annotation.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class Spring入门总结 {
	//模拟注解
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface Component {}
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD) @interface Autowired {}
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface PostConstruct {}

	//模拟容器：管理 Bean 的注册表
	static class 容器 {
		Map<Class<?>, Object> beans = new HashMap<>();

		//1. 注册 Bean（模拟 @Component 扫描）
		void register(Class<?> clazz) throws Exception {
			Object obj = clazz.getDeclaredConstructor().newInstance();   // 实例化
			System.out.println("注册 Bean: " + clazz.getSimpleName() + " (实例化)");
			beans.put(clazz, obj);
		}

		//2. 依赖注入（模拟 @Autowired 字段注入）
		void inject() throws Exception {
			for (Object bean : beans.values()) {
				for (Field f : bean.getClass().getDeclaredFields()) {
					if (f.isAnnotationPresent(Autowired.class)) {
						Object dep = beans.get(f.getType());   // 按类型找依赖
						if (dep == null) throw new IllegalStateException("找不到依赖: " + f.getType());
						f.setAccessible(true);
						f.set(bean, dep);
						System.out.println("注入: " + bean.getClass().getSimpleName() + "." + f.getName()
							+ " ← " + dep.getClass().getSimpleName());
					}
				}
			}
		}

		//3. 初始化回调（模拟 @PostConstruct）
		void init() throws Exception {
			for (Object bean : beans.values()) {
				for (Method m : bean.getClass().getDeclaredMethods()) {
					if (m.isAnnotationPresent(PostConstruct.class)) {
						m.setAccessible(true);
						m.invoke(bean);
					}
				}
			}
		}

		<T> T get(Class<T> clazz) { return clazz.cast(beans.get(clazz)); }
	}

	//===== 模拟业务组件 =====
	@Component
	static class UserDao {
		public String find() { return "用户数据"; }
		@PostConstruct void init() { System.out.println("UserDao @PostConstruct 初始化"); }
	}

	@Component
	static class UserService {
		@Autowired UserDao userDao;   // 容器注入
		public String query() { return userDao.find(); }
	}

	public static void main(String[] args) throws Exception {
		容器 ctx = new 容器();
		//模拟组件扫描：注册两个 @Component
		ctx.register(UserDao.class);
		ctx.register(UserService.class);
		//IOC 容器完成注入与初始化
		ctx.inject();
		ctx.init();
		//从容器取 Bean 使用（不再自己 new）
		UserService service = ctx.get(UserService.class);
		System.out.println("调用结果=" + service.query());
		System.out.println("单例验证: 两次取到同一对象=" + (ctx.get(UserService.class) == service));
	}
}
