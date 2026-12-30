//Spring Cloud 微服务基础练习：模拟服务注册中心、心跳剔除、客户端负载均衡与配置中心
//2026.12.28

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class SpringCloud微服务基础总结 {
	static class Instance {
		String id, host;
		int port;
		long lastHeartbeat;
		Instance(String id, String host, int port) {
			this.id = id; this.host = host; this.port = port; this.lastHeartbeat = System.currentTimeMillis();
		}
		public String toString() { return id + "@" + host + ":" + port; }
	}

	static class Registry {
		final Map<String, Map<String, Instance>> services = new ConcurrentHashMap<>();
		void register(String service, Instance inst) {
			services.computeIfAbsent(service, k -> new ConcurrentHashMap<>()).put(inst.id, inst);
		}
		void heartbeat(String service, String id) {
			Instance inst = services.getOrDefault(service, Map.of()).get(id);
			if (inst != null) inst.lastHeartbeat = System.currentTimeMillis();
		}
		void evict(String service, long ttlMs) {
			Map<String, Instance> map = services.getOrDefault(service, Map.of());
			long now = System.currentTimeMillis();
			map.entrySet().removeIf(e -> now - e.getValue().lastHeartbeat > ttlMs);
		}
		List<Instance> discover(String service) {
			return new ArrayList<>(services.getOrDefault(service, Map.of()).values());
		}
	}

	static class RoundRobinLoadBalancer {
		final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();
		Instance choose(List<Instance> instances) {
			if (instances.isEmpty()) throw new IllegalStateException("无可用实例");
			List<Instance> sorted = new ArrayList<>(instances);
			sorted.sort(Comparator.comparing(i -> i.id));
			int idx = Math.abs(counters.computeIfAbsent("svc", k -> new AtomicInteger()).getAndIncrement() % sorted.size());
			return sorted.get(idx);
		}
	}

	static class ConfigCenter {
		final Map<String, String> configs = new ConcurrentHashMap<>();
		void publish(String key, String value) { configs.put(key, value); }
		String get(String key, String defaultValue) { return configs.getOrDefault(key, defaultValue); }
	}

	public static void main(String[] args) throws Exception {
		Registry registry = new Registry();
		registry.register("lab-api", new Instance("lab-1", "10.0.1.11", 8080));
		registry.register("lab-api", new Instance("lab-2", "10.0.1.12", 8080));
		registry.register("lab-api", new Instance("lab-3", "10.0.1.13", 8080));

		RoundRobinLoadBalancer lb = new RoundRobinLoadBalancer();
		List<Instance> alive = registry.discover("lab-api");
		for (int i = 0; i < 6; i++) System.out.println("调用 " + i + " -> " + lb.choose(alive));

		ConfigCenter cc = new ConfigCenter();
		cc.publish("lab-api.timeout.ms", "2000");
		System.out.println("配置 timeout=" + cc.get("lab-api.timeout.ms", "1000"));
		Thread.sleep(20);
		registry.evict("lab-api", 10); // 超过心跳 TTL，模拟实例全部剔除
		System.out.println("剔除后可用实例数=" + registry.discover("lab-api").size());
	}
}
