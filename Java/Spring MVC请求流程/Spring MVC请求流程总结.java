//Spring MVC 请求流程练习：用无依赖的迷你 DispatcherServlet 模拟 HandlerMapping、HandlerAdapter、Interceptor 与异常解析
//2026.12.14

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.util.*;

class SpringMVC请求流程总结 {
	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface RequestMapping { String value(); String method() default "GET"; }

	@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
	@interface ExceptionHandler { Class<? extends Throwable> value(); }

	//请求上下文（模拟 HttpServletRequest / HttpServletResponse）
	static class Request {
		String path; String method; Map<String,String> params = new HashMap<>();
		Request(String path, String method) { this.path = path; this.method = method; }
	}
	static class Response { String body; int status = 200; }

	//处理器方法封装
	static class Handler {
		Object bean; Method method; RequestMapping mapping;
		Handler(Object bean, Method method, RequestMapping mapping) {
			this.bean = bean; this.method = method; this.mapping = mapping;
		}
	}

	interface Interceptor {
		default boolean preHandle(Request req, Response resp) { return true; }
		default void postHandle(Request req, Response resp) {}
		default void afterCompletion(Request req, Response resp) {}
	}

	//迷你 DispatcherServlet
	static class DispatcherServlet {
		List<Handler> mappings = new ArrayList<>();
		List<Interceptor> interceptors = new ArrayList<>();
		Map<Class<? extends Throwable>, Handler> exceptionHandlers = new HashMap<>();

		void registerController(Object controller) {
			for (Method m : controller.getClass().getDeclaredMethods()) {
				RequestMapping rm = m.getAnnotation(RequestMapping.class);
				if (rm != null) mappings.add(new Handler(controller, m, rm));
				ExceptionHandler eh = m.getAnnotation(ExceptionHandler.class);
				if (eh != null) exceptionHandlers.put(eh.value(), new Handler(controller, m, null));
			}
		}

		//getHandler：按路径与方法匹配
		Handler getHandler(Request req) {
			for (Handler h : mappings) {
				if (h.mapping.value().equals(req.path) && h.mapping.method().equals(req.method)) return h;
			}
			return null;
		}

		//doDispatch 主流程
		void doDispatch(Request req, Response resp) {
			System.out.println("请求进入 DispatcherServlet: " + req.method + " " + req.path);
			Handler handler = getHandler(req);
			if (handler == null) { resp.status = 404; resp.body = "404 Not Found"; return; }

			for (Interceptor it : interceptors) {
				if (!it.preHandle(req, resp)) { System.out.println("  preHandle 拦截，流程终止"); return; }
			}
			try {
				//HandlerAdapter 调用 Handler
				Object result = handler.method.invoke(handler.bean, req, resp);
				if (result != null) resp.body = result.toString();
				for (int i = interceptors.size() - 1; i >= 0; i--) interceptors.get(i).postHandle(req, resp);
			} catch (Exception e) {
				Throwable cause = e.getCause() != null ? e.getCause() : e;
				Handler eh = exceptionHandlers.get(cause.getClass());
				if (eh != null) {
					try { resp.body = eh.method.invoke(eh.bean, cause).toString(); resp.status = 400; }
					catch (Exception ignore) {}
				} else { resp.status = 500; resp.body = "500"; }
			} finally {
				for (int i = interceptors.size() - 1; i >= 0; i--) interceptors.get(i).afterCompletion(req, resp);
			}
		}
	}

	//Controller
	static class UserController {
		@RequestMapping(value="/user/list", method="GET")
		public String list(Request req, Response resp) {
			return "users=" + req.params.getOrDefault("dept", "all");
		}
		@RequestMapping(value="/user/save", method="POST")
		public String save(Request req, Response resp) {
			if (req.params.get("name") == null) throw new IllegalArgumentException("name 不能为空");
			return "saved:" + req.params.get("name");
		}
		@ExceptionHandler(IllegalArgumentException.class)
		public String handleIllegalArgument(Throwable e) { return "400 " + e.getMessage(); }
	}

	public static void main(String[] args) {
		DispatcherServlet ds = new DispatcherServlet();
		ds.registerController(new UserController());
		ds.interceptors.add(new Interceptor() {
			public boolean preHandle(Request req, Response resp) {
				System.out.println("  Interceptor.preHandle"); return true;
			}
			public void postHandle(Request req, Response resp) { System.out.println("  Interceptor.postHandle"); }
			public void afterCompletion(Request req, Response resp) { System.out.println("  Interceptor.afterCompletion, status=" + resp.status); }
		});

		Request r1 = new Request("/user/list", "GET"); r1.params.put("dept", "技术部");
		Response s1 = new Response(); ds.doDispatch(r1, s1);
		System.out.println("  响应: " + s1.status + " " + s1.body);

		Request r2 = new Request("/user/save", "POST"); r2.params.put("name", "张三");
		Response s2 = new Response(); ds.doDispatch(r2, s2);
		System.out.println("  响应: " + s2.status + " " + s2.body);

		Request r3 = new Request("/user/save", "POST");
		Response s3 = new Response(); ds.doDispatch(r3, s3);
		System.out.println("  响应(异常解析): " + s3.status + " " + s3.body);

		Response s4 = new Response(); ds.doDispatch(new Request("/unknown", "GET"), s4);
		System.out.println("  响应(未匹配): " + s4.status + " " + s4.body);
	}
}
