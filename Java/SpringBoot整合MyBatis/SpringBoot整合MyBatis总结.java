//SpringBoot 整合 MyBatis 练习：模拟分层调用（Controller -> Service -> Mapper）、@Transactional 回滚与 REST 响应
//2026.12.16

import java.util.*;

public class SpringBoot整合MyBatis总结 {
	static class Dept {
		long id; String name;
		Dept(long id, String name) { this.id=id; this.name=name; }
		public String toString() { return "{id=" + id + ", name='" + name + "'}"; }
	}
	static class Result<T> {
		int code; String message; T data;
		Result(int code, String message, T data) { this.code=code; this.message=message; this.data=data; }
		public String toString() { return "{code=" + code + ", message='" + message + "', data=" + data + "}"; }
	}

	//Mapper 层：模拟 XML 映射
	static class DeptMapper {
		Map<Long, Dept> db = new LinkedHashMap<>();
		long seq = 1;
		int insert(Dept dept) {
			dept.id = seq++;
			db.put(dept.id, dept);
			System.out.println("  [Mapper] INSERT -> id=" + dept.id);
			return 1;
		}
		Dept selectById(long id) { return db.get(id); }
	}

	//Service 层：模拟 @Transactional
	static class DeptService {
		DeptMapper mapper;
		DeptService(DeptMapper mapper) { this.mapper = mapper; }

		Result<Long> create(String name) {
			if (name == null || name.isBlank()) return new Result<>(400, "部门名称不能为空", null);
			Map<Long, Dept> snapshot = new LinkedHashMap<>(mapper.db);
			long oldSeq = mapper.seq;
			try {
				System.out.println("  [Service] 开启事务");
				mapper.insert(new Dept(0, name));
				if (name.contains("失败")) throw new RuntimeException("模拟异常，触发回滚");
				System.out.println("  [Service] 提交事务");
				return new Result<>(201, "Created", oldSeq);
			} catch (RuntimeException e) {
				mapper.db = snapshot; mapper.seq = oldSeq;
				System.out.println("  [Service] 回滚事务: " + e.getMessage());
				return new Result<>(500, "创建失败", null);
			}
		}

		Result<Dept> getById(long id) {
			Dept d = mapper.selectById(id);
			return d == null ? new Result<>(404, "部门不存在", null) : new Result<>(200, "OK", d);
		}
	}

	//Controller 层：模拟 REST 接口
	static class DeptController {
		DeptService service;
		DeptController(DeptService service) { this.service = service; }
		Result<Long> create(String name) { return service.create(name); }
		Result<Dept> get(long id) { return service.getById(id); }
	}

	public static void main(String[] args) {
		DeptController controller = new DeptController(new DeptService(new DeptMapper()));
		System.out.println("POST /api/v1/depts 正常:");
		System.out.println("  -> " + controller.create("检验科"));
		System.out.println("GET /api/v1/depts/1:");
		System.out.println("  -> " + controller.get(1));
		System.out.println("POST /api/v1/depts 参数为空:");
		System.out.println("  -> " + controller.create(""));
		System.out.println("POST /api/v1/depts 触发事务回滚:");
		System.out.println("  -> " + controller.create("失败部门"));
		System.out.println("GET /api/v1/depts/2 (回滚后不存在):");
		System.out.println("  -> " + controller.get(2));
	}
}
