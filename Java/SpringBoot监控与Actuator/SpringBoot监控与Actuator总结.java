//SpringBoot 监控与 Actuator 练习：实现端点注册、健康聚合与指标快照
//2026.12.22

import java.util.*;
import java.lang.annotation.*;

public class SpringBoot监控与Actuator总结 {
	interface HealthIndicator { String name(); boolean healthy(); String detail(); }

	static class HealthResult {
		String status;
		Map<String, String> details = new LinkedHashMap<>();
		HealthResult(String status) { this.status = status; }
		public String toString() { return "HealthResult{" + status + ", details=" + details + "}"; }
	}

	static class HealthEndpoint {
		final List<HealthIndicator> indicators = new ArrayList<>();
		HealthResult health() {
			HealthResult r = new HealthResult("UP");
			for (HealthIndicator ind : indicators) {
				boolean ok = ind.healthy();
				r.details.put(ind.name(), ok ? "UP(" + ind.detail() + ")" : "DOWN(" + ind.detail() + ")");
				if (!ok) r.status = "DOWN";
			}
			return r;
		}
	}

	static class MeterRegistry {
		final Map<String, Long> counters = new LinkedHashMap<>();
		void increment(String name) { counters.merge(name, 1L, Long::sum); }
		Map<String, Long> snapshot() { return Collections.unmodifiableMap(counters); }
	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface Endpoint { String id(); }

	@Endpoint(id = "dbcheck")
	static class CustomEndpoint {
		@ReadOperationMarker
		public String status() { return "dbcheck=UP"; }
	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface ReadOperationMarker {}

	public static void main(String[] args) throws Exception {
		HealthEndpoint health = new HealthEndpoint();
		health.indicators.add(new HealthIndicator() {
			public String name() { return "db"; }
			public boolean healthy() { return true; }
			public String detail() { return "connections=8/50"; }
		});
		health.indicators.add(new HealthIndicator() {
			public String name() { return "diskSpace"; }
			public boolean healthy() { return false; }
			public String detail() { return "free=120MB"; }
		});
		System.out.println("/actuator/health -> " + health.health());

		MeterRegistry registry = new MeterRegistry();
		for (int i = 0; i < 3; i++) registry.increment("http.server.requests");
		registry.increment("jvm.gc.pause");
		System.out.println("/actuator/metrics -> " + registry.snapshot());

		CustomEndpoint ep = new CustomEndpoint();
		for (java.lang.reflect.Method m : CustomEndpoint.class.getDeclaredMethods()) {
			if (m.isAnnotationPresent(ReadOperationMarker.class)) {
				System.out.println("/actuator/" + CustomEndpoint.class.getAnnotation(Endpoint.class).id() + " -> " + m.invoke(ep));
			}
		}
	}
}
