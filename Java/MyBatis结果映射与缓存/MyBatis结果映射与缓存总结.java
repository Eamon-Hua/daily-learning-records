//MyBatis 结果映射与缓存练习：模拟 resultMap 列映射、一对多分组装配、一级/二级缓存命中与写后失效
//2026.12.15

import java.util.*;

public class MyBatis结果映射与缓存总结 {
	static class User {
		int id; String userName; String deptName; List<String> orders = new ArrayList<>();
		User(int id, String userName, String deptName) { this.id=id; this.userName=userName; this.deptName=deptName; }
		public String toString() { return id + ":" + userName + "(" + deptName + ") 订单=" + orders; }
	}

	//模拟数据库表
	static Map<Integer, String[]> db = new LinkedHashMap<>();
	static {
		db.put(1, new String[]{"张三", "技术部"});
		db.put(2, new String[]{"李四", "销售部"});
	}
	static Map<Integer, List<String>> orderDb = new HashMap<>();
	static {
		orderDb.put(1, List.of("ORD-001", "ORD-002"));
		orderDb.put(2, List.of("ORD-003"));
	}

	//模拟 SqlSession：含一级缓存与 namespace 级二级缓存
	static class SqlSession {
		Map<String, User> localCache = new HashMap<>();     //一级缓存（会话级）
		static Map<String, User> secondCache = new HashMap<>(); //二级缓存（namespace 级）
		static int dataVersion = 0;                          //全局数据版本，写操作递增
		int localVersion = 0;
		int dbQueries = 0;

		User copy(User u) {
			User c = new User(u.id, u.userName, u.deptName);
			c.orders.addAll(u.orders);
			return c;
		}

		User selectUser(int id) {
			if (localVersion != dataVersion) localCache.clear();
			localVersion = dataVersion;
			String key = "selectUser:" + id;
			if (localCache.containsKey(key)) { System.out.println("  命中一级缓存: " + key); return localCache.get(key); }
			if (secondCache.containsKey(key)) {
				System.out.println("  命中二级缓存: " + key);
				User cached = copy(secondCache.get(key));
				localCache.put(key, cached);
				return cached;
			}
			dbQueries++;
			String[] row = db.get(id);
			if (row == null) return null;
			User u = new User(id, row[0], row[1]);          //resultMap 列映射
			u.orders.addAll(orderDb.getOrDefault(id, List.of())); //collection 分组装配
			localCache.put(key, copy(u));
			secondCache.put(key, copy(u));
			System.out.println("  查询数据库: " + key);
			return u;
		}

		void updateUserName(int id, String newName) {
			db.put(id, new String[]{newName, db.get(id)[1]});
			localCache.clear();                              //写操作清空当前会话一级缓存
			secondCache.clear();                             //同一 namespace 写操作清空二级缓存
			dataVersion++;                                   //其他会话的一级缓存随之失效
			localVersion = dataVersion;
			System.out.println("  执行 UPDATE 并清空一级/二级缓存");
		}

		void close() { localCache.clear(); }
	}

	public static void main(String[] args) {
		SqlSession s1 = new SqlSession();
		System.out.println("会话1 第一次查询:");
		System.out.println("  -> " + s1.selectUser(1));
		System.out.println("会话1 第二次查询（同 SqlSession）:");
		System.out.println("  -> " + s1.selectUser(1));
		System.out.println("  数据库查询次数=" + s1.dbQueries);

		SqlSession s2 = new SqlSession();
		System.out.println("会话2 查询同一条（跨 SqlSession，命中二级缓存）:");
		System.out.println("  -> " + s2.selectUser(1));
		System.out.println("  数据库查询次数=" + s2.dbQueries);

		System.out.println("会话1 执行写操作:");
		s1.updateUserName(1, "张三丰");

		System.out.println("会话2 再次查询（缓存已失效）:");
		System.out.println("  -> " + s2.selectUser(1));
	}
}
