//Spring MVC 接口设计练习：用无依赖方式模拟参数绑定、JSON 序列化、RESTful 路由与统一返回
//2026.12.14

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

class SpringMVC接口设计总结 {
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
	@interface RequestMapping { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface GetMapping { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface PostMapping { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface PutMapping { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface DeleteMapping { String value(); }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
	@interface PathVariable { String value() default ""; }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
	@interface RequestParam { String value() default ""; String defaultValue() default ""; }
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
	@interface RequestBody {}

	static class Request {
		String method, path, body;
		Map<String,String> query = new HashMap<>();
		Request(String method, String path) { this.method = method; this.path = path; }
	}

	//统一返回结构
	static class Result<T> {
		int code; String message; T data;
		Result(int code, String message, T data) { this.code = code; this.message = message; this.data = data; }
		public String toString() { return "{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":" + data + "}"; }
	}

	//DTO 与 VO
	static class UserDTO { String name; int age; UserDTO(String name, int age) { this.name=name; this.age=age; } }
	static class UserVO {
		long id; String name; int age;
		UserVO(long id, String name, int age) { this.id=id; this.name=name; this.age=age; }
		public String toString() { return "{\"id\":"+id+",\"name\":\""+name+"\",\"age\":"+age+"}"; }
	}

	static class Route {
		String method, pattern; Method handler; Object bean;
		Route(String method, String pattern, Method handler, Object bean) {
			this.method=method; this.pattern=pattern; this.handler=handler; this.bean=bean;
		}
	}

	//迷你 RESTful 分发器
	static class Dispatcher {
		List<Route> routes = new ArrayList<>();
		Map<Long, UserVO> db = new HashMap<>();
		long seq = 1;

		void register(Object controller) {
			String prefix = controller.getClass().getAnnotation(RequestMapping.class).value();
			for (Method m : controller.getClass().getDeclaredMethods()) {
				String verb = null, sub = null;
				if (m.isAnnotationPresent(GetMapping.class)) { verb="GET"; sub=m.getAnnotation(GetMapping.class).value(); }
				else if (m.isAnnotationPresent(PostMapping.class)) { verb="POST"; sub=m.getAnnotation(PostMapping.class).value(); }
				else if (m.isAnnotationPresent(PutMapping.class)) { verb="PUT"; sub=m.getAnnotation(PutMapping.class).value(); }
				else if (m.isAnnotationPresent(DeleteMapping.class)) { verb="DELETE"; sub=m.getAnnotation(DeleteMapping.class).value(); }
				if (verb != null) routes.add(new Route(verb, prefix + sub, m, controller));
			}
		}

		//按路径与方法匹配，并提取 {id} 路径变量
		Map<String,String> match(Route r, String path) {
			String[] p = r.pattern.split("/"), q = path.split("/");
			if (p.length != q.length) return null;
			Map<String,String> vars = new HashMap<>();
			for (int i = 0; i < p.length; i++) {
				if (p[i].startsWith("{") && p[i].endsWith("}")) vars.put(p[i].substring(1, p[i].length()-1), q[i]);
				else if (!p[i].equals(q[i])) return null;
			}
			return vars;
		}

		//参数绑定
		Object[] bind(Method m, Request req, Map<String,String> vars) throws Exception {
			Parameter[] ps = m.getParameters();
			Object[] args = new Object[ps.length];
			for (int i = 0; i < ps.length; i++) {
				Parameter p = ps[i];
				if (p.isAnnotationPresent(PathVariable.class)) {
					args[i] = Long.valueOf(vars.get(p.getAnnotation(PathVariable.class).value()));
				} else if (p.isAnnotationPresent(RequestParam.class)) {
					RequestParam rp = p.getAnnotation(RequestParam.class);
					String v = req.query.getOrDefault(rp.value(), rp.defaultValue());
					args[i] = p.getType() == int.class ? Integer.valueOf(v) : v;
				} else if (p.isAnnotationPresent(RequestBody.class)) {
					args[i] = parseJson(req.body);   //模拟 Jackson 反序列化
				}
			}
			return args;
		}

		//极简 JSON 解析（仅用于本演示的 name/age 两个字段）
		UserDTO parseJson(String json) {
			String name = json.replaceAll(".*\"name\"\\s*:\\s*\"([^\"]+)\".*", "$1");
			int age = Integer.parseInt(json.replaceAll(".*\"age\"\\s*:\\s*(\\d+).*", "$1"));
			return new UserDTO(name, age);
		}

		Object dispatch(Request req) throws Exception {
			for (Route r : routes) {
				if (!r.method.equals(req.method)) continue;
				Map<String,String> vars = match(r, req.path);
				if (vars == null) continue;
				Object[] args = bind(r.handler, req, vars);
				return r.handler.invoke(r.bean, args);
			}
			return new Result<>(404, "Not Found", null);
		}
	}

	@RequestMapping("/api/v1/users")
	static class UserController {
		Dispatcher d;
		UserController(Dispatcher d) { this.d = d; }

		@GetMapping("/{id}")
		public Result<UserVO> get(@PathVariable("id") Long id) {
			UserVO u = d.db.get(id);
			return u == null ? new Result<>(404, "用户不存在", null) : new Result<>(200, "OK", u);
		}
		@PostMapping("")
		public Result<Long> create(@RequestBody UserDTO dto) {
			if (dto.name == null || dto.name.isEmpty()) return new Result<>(400, "name 不能为空", null);
			long id = d.seq++;
			d.db.put(id, new UserVO(id, dto.name, dto.age));
			return new Result<>(201, "Created", id);
		}
		@PutMapping("/{id}")
		public Result<Void> update(@PathVariable("id") Long id, @RequestBody UserDTO dto) {
			if (!d.db.containsKey(id)) return new Result<>(404, "用户不存在", null);
			d.db.put(id, new UserVO(id, dto.name, dto.age));
			return new Result<>(200, "OK", null);
		}
		@DeleteMapping("/{id}")
		public Result<Void> delete(@PathVariable("id") Long id) {
			d.db.remove(id);
			return new Result<>(204, "No Content", null);
		}
	}

	public static void main(String[] args) throws Exception {
		//自定义 @RequestMapping（类级）
		Dispatcher d = new Dispatcher();
		d.register(new UserController(d));

		Request r1 = new Request("POST", "/api/v1/users"); r1.body = "{\"name\":\"张三\",\"age\":25}";
		System.out.println("POST -> " + d.dispatch(r1));

		Request r2 = new Request("GET", "/api/v1/users/1");
		System.out.println("GET  -> " + d.dispatch(r2));

		Request r3 = new Request("PUT", "/api/v1/users/1"); r3.body = "{\"name\":\"李四\",\"age\":26}";
		System.out.println("PUT  -> " + d.dispatch(r3));
		System.out.println("GET  -> " + d.dispatch(r2));

		Request r4 = new Request("DELETE", "/api/v1/users/1");
		System.out.println("DELETE -> " + d.dispatch(r4));
		System.out.println("GET  -> " + d.dispatch(r2));
	}
}
