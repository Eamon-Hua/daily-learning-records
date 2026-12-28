//SpringBoot 自动配置练习：用无依赖方式模拟起步依赖触发、@ConditionalOnClass/@ConditionalOnMissingBean、配置绑定
//2026.12.16

import java.lang.annotation.*;
import java.util.*;

public class SpringBoot自动配置总结 {
	//模拟条件注解与配置属性注解
	@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.TYPE, ElementType.METHOD})
	@interface ConditionalOnClass { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface ConditionalOnMissingBean { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
	@interface ConfigurationProperties { String prefix(); }

	static class RedisProperties {
		String host = "localhost"; int port = 6379;
		public String toString() { return host + ":" + port; }
	}

	//模拟应用容器与 classpath
	static class ApplicationContext {
		Set<String> classpath = new HashSet<>();
		Map<String,Object> beans = new LinkedHashMap<>();
		Map<String,String> config = new HashMap<>();   //模拟 application.yml 扁平化后的键值

		Object getBean(String name) { return beans.get(name); }
		boolean hasClass(String name) { return classpath.contains(name); }

		//模拟 Spring Boot 条件评估与自动配置类执行
		void runAutoConfiguration() {
			//RedisAutoConfiguration: @ConditionalOnClass(RedisTemplate.class)
			if (hasClass("RedisTemplate")) {
				System.out.println("  RedisAutoConfiguration 条件满足(classpath 含 RedisTemplate)");
				bindConfig();
				//@ConditionalOnMissingBean("redisTemplate")
				if (!beans.containsKey("redisTemplate")) {
					beans.put("redisTemplate", "RedisTemplate@" + config.get("app.redis.host") + ":" + config.get("app.redis.port"));
					System.out.println("  注册自动配置 Bean: redisTemplate");
				} else {
					System.out.println("  容器已有自定义 redisTemplate，自动配置退让");
				}
			} else {
				System.out.println("  RedisAutoConfiguration 条件不满足，跳过");
			}
		}

		void bindConfig() {
			for (Map.Entry<String,String> e : config.entrySet()) {
				if (e.getKey().startsWith("app.redis.")) System.out.println("  绑定配置 " + e.getKey() + "=" + e.getValue());
			}
		}
	}

	public static void main(String[] args) {
		//场景1：未引入 starter，classpath 无 RedisTemplate
		System.out.println("场景1: 未引入 spring-boot-starter-data-redis");
		ApplicationContext c1 = new ApplicationContext();
		c1.runAutoConfiguration();
		System.out.println("  redisTemplate = " + c1.getBean("redisTemplate"));

		//场景2：引入 starter，自动配置生效
		System.out.println("场景2: 引入 spring-boot-starter-data-redis");
		ApplicationContext c2 = new ApplicationContext();
		c2.classpath.add("RedisTemplate");
		c2.config.put("app.redis.host", "127.0.0.1");
		c2.config.put("app.redis.port", "6380");
		c2.runAutoConfiguration();
		System.out.println("  redisTemplate = " + c2.getBean("redisTemplate"));

		//场景3：用户自定义 Bean 优先，自动配置退让
		System.out.println("场景3: 用户自定义 redisTemplate Bean");
		ApplicationContext c3 = new ApplicationContext();
		c3.classpath.add("RedisTemplate");
		c3.beans.put("redisTemplate", "CustomRedisTemplate");
		c3.runAutoConfiguration();
		System.out.println("  redisTemplate = " + c3.getBean("redisTemplate"));
	}
}
