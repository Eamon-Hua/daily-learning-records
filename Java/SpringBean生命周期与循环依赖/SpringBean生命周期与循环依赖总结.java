//Spring Bean 生命周期与三级缓存练习：模拟 A/B 循环依赖的创建与早期代理暴露
//2026.12.21

import java.util.*;
import java.util.function.Supplier;

public class SpringBean生命周期与循环依赖总结 {
	static final Map<String, Object> SINGLETONS = new LinkedHashMap<>();
	static final Map<String, Object> EARLY = new LinkedHashMap<>();
	static final Map<String, Supplier<Object>> FACTORIES = new LinkedHashMap<>();
	static final Set<String> CREATING = new HashSet<>();
	static final List<String> LOG = new ArrayList<>();

	static Object getBean(String name) {
		if (SINGLETONS.containsKey(name)) return SINGLETONS.get(name);
		if (EARLY.containsKey(name)) return EARLY.get(name);
		Supplier<Object> factory = FACTORIES.get(name);
		if (factory != null) {
			Object ref = factory.get();
			EARLY.put(name, ref);
			FACTORIES.remove(name);
			LOG.add("从三级缓存生成早期引用: " + name);
			return ref;
		}
		if (!CREATING.add(name)) throw new IllegalStateException("无法解决的循环依赖: " + name);
		LOG.add("实例化: " + name);
		Object bean = new Bean(name);
		// 实例化后提前暴露工厂，此时尚未填充属性、尚未执行 AOP 后置处理
		FACTORIES.put(name, () -> wrapProxy(bean));
		populate(bean);
		SINGLETONS.put(name, wrapProxy(bean));
		EARLY.remove(name);
		FACTORIES.remove(name);
		CREATING.remove(name);
		LOG.add("初始化完成并放入一级缓存: " + name);
		return SINGLETONS.get(name);
	}

	static void populate(Object raw) {
		Bean b = (Bean) raw;
		if (b.name.equals("A")) {
			LOG.add("A 填充属性 B -> 触发 getBean(B)");
			b.ref = getBean("B");
		} else if (b.name.equals("B")) {
			LOG.add("B 填充属性 A -> 触发 getBean(A)");
			b.ref = getBean("A");
		}
	}

	// 模拟 AbstractAutoProxyCreator 的提前代理生成
	static Object wrapProxy(Object raw) {
		Bean b = (Bean) raw;
		if (b.proxied) return b;
		b.proxied = true;
		return b;
	}

	static class Bean {
		String name;
		Object ref;
		boolean proxied;
		Bean(String name) { this.name = name; }
		public String toString() { return "Bean(" + name + ", proxy=" + proxied + ", ref=" + (ref == null ? "null" : ((Bean) ref).name) + ")"; }
	}

	public static void main(String[] args) {
		Object a = getBean("A");
		System.out.println("=== 创建顺序 ===");
		LOG.forEach(System.out::println);
		System.out.println("\n=== 结果 ===");
		System.out.println("A = " + a);
		System.out.println("B = " + SINGLETONS.get("B"));
		System.out.println("B.ref == A ? " + (((Bean) SINGLETONS.get("B")).ref == a));
		System.out.println("一级缓存=" + SINGLETONS.keySet() + " 二级缓存=" + EARLY.keySet() + " 三级缓存=" + FACTORIES.keySet());
	}
}
