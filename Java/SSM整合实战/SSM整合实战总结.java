//SSM 整合实战练习：模拟 Controller -> Service -> Mapper 分层调用、统一事务边界与接口联调错误码
//2026.12.17

import java.util.*;

public class SSM整合实战总结 {
	//Entity
	static class LabItem { long id; String name; String code; LabItem(long id, String name, String code) { this.id=id; this.name=name; this.code=code; } }
	//DTO（写请求）
	static class LabItemDTO { String name; String code; LabItemDTO(String name, String code) { this.name=name; this.code=code; } }
	//VO（响应）
	static class LabItemVO {
		long id; String name; String code;
		LabItemVO(LabItem e) { this.id=e.id; this.name=e.name; this.code=e.code; }
		public String toString() { return "{id=" + id + ", name='" + name + "', code='" + code + "'}"; }
	}
	static class Result<T> {
		int code; String message; T data;
		Result(int code, String message, T data) { this.code=code; this.message=message; this.data=data; }
		public String toString() { return "{code=" + code + ", msg='" + message + "', data=" + data + "}"; }
	}

	//Mapper 层（模拟 MyBatis XML 映射）
	static class LabItemMapper {
		Map<Long, LabItem> db = new LinkedHashMap<>();
		long seq = 1;
		int insert(String name, String code) { db.put(seq, new LabItem(seq++, name, code)); return 1; }
		LabItem selectById(long id) { return db.get(id); }
		LabItem selectByCode(String code) {
			for (LabItem e : db.values()) if (e.code.equals(code)) return e;
			return null;
		}
	}

	//Service 层：事务边界与业务校验
	static class LabItemService {
		LabItemMapper mapper;
		LabItemService(LabItemMapper mapper) { this.mapper = mapper; }

		Result<Long> create(LabItemDTO dto) {
			if (dto.name == null || dto.name.isBlank() || dto.code == null || dto.code.isBlank())
				return new Result<>(400, "参数校验失败", null);
			if (mapper.selectByCode(dto.code) != null)
				return new Result<>(409, "项目编码已存在", null);

			Map<Long, LabItem> snapshot = new LinkedHashMap<>(mapper.db);
			long oldSeq = mapper.seq;
			try {
				System.out.println("  [Service] @Transactional 开启");
				mapper.insert(dto.name, dto.code);
				if (dto.name.contains("异常")) throw new RuntimeException("模拟数据库异常");
				System.out.println("  [Service] 提交事务");
				return new Result<>(201, "Created", oldSeq);
			} catch (RuntimeException e) {
				mapper.db = snapshot; mapper.seq = oldSeq;
				System.out.println("  [Service] 事务回滚");
				return new Result<>(500, "服务端异常", null);
			}
		}

		Result<LabItemVO> getById(long id) {
			LabItem e = mapper.selectById(id);
			return e == null ? new Result<>(404, "项目不存在", null) : new Result<>(200, "OK", new LabItemVO(e));
		}
	}

	//Controller 层：参数校验与响应封装
	static class LabItemController {
		LabItemService service;
		LabItemController(LabItemService service) { this.service = service; }
		Result<Long> create(LabItemDTO dto) { return service.create(dto); }
		Result<LabItemVO> get(long id) { return service.getById(id); }
	}

	public static void main(String[] args) {
		LabItemController c = new LabItemController(new LabItemService(new LabItemMapper()));
		System.out.println("POST /lab-items 正常 -> " + c.create(new LabItemDTO("血常规", "CBC")));
		System.out.println("GET  /lab-items/1  -> " + c.get(1));
		System.out.println("POST /lab-items 编码重复 -> " + c.create(new LabItemDTO("血常规复检", "CBC")));
		System.out.println("POST /lab-items 参数缺失 -> " + c.create(new LabItemDTO("", "LFT")));
		System.out.println("POST /lab-items 触发事务回滚 -> " + c.create(new LabItemDTO("异常项目", "ERR")));
		System.out.println("GET  /lab-items/2 回滚后 -> " + c.get(2));
	}
}
