//HashMap 源码的练习，put 流程、扩容、树化、key 设计
//2026.11.30

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HashMap源码总结 {
	public static void main(String[] args) {
		//默认构造：数组 lazily 初始化，第一次 put 才分配 16
		Map<String, Integer> map = new HashMap<>();
		System.out.println("空 map size:" + map.size());

		//put 覆盖：相同 key 返回旧值
		System.out.println("put a:" + map.put("a", 1));
		System.out.println("put a 覆盖,旧值:" + map.put("a", 100) + " 新值:" + map.get("a"));

		//null key 存在 table[0]
		map.put(null, -1);
		System.out.println("null key:" + map.get(null));

		//初始容量 17 向上取 2 的幂：正常使用不会触发中途扩容（容量 32，阈值 24）
		Map<String, Integer> sized = new HashMap<>(17);
		for (int i = 0; i < 24; i++) {
			sized.put("k" + i, i);
		}
		System.out.println("24 个元素后的 sized size:" + sized.size());

		//key 必须同时重写 hashCode 和 equals：只重写 equals 时两个"相等"对象会被当成两个 key
		Map<只等值Key, String> bad = new HashMap<>();
		bad.put(new 只等值Key(1), "first");
		bad.put(new 只等值Key(1), "second");
		System.out.println("只重写 equals,size 应为 2:" + bad.size());

		Map<完整Key, String> good = new HashMap<>();
		good.put(new 完整Key(1), "first");
		good.put(new 完整Key(1), "second");
		System.out.println("两个都重写,size 应为 1:" + good.size());

		//批量操作与遍历
		Map<String, Integer> score = new HashMap<>(Map.of("语文", 90, "数学", 85));
		score.putIfAbsent("英语", 78);          // 不存在才放
		score.computeIfAbsent("物理", k -> 0);  // 不存在就计算放入
		score.computeIfPresent("数学", (k, v) -> v + 5); // 存在才改
		System.out.println("compute 后:" + score);

		for (Map.Entry<String, Integer> e : score.entrySet()) {
			System.out.println("entry:" + e.getKey() + "=" + e.getValue());
		}
		score.forEach((k, v) -> System.out.println("forEach:" + k + "=" + v));

		//getOrDefault 与 merge
		System.out.println("getOrDefault 缺省:" + score.getOrDefault("化学", 0));
		score.merge("语文", 10, Integer::sum); // 存在则 value+10
		System.out.println("merge 后语文:" + score.get("语文"));
	}
}

//故意只重写 equals，不重写 hashCode
class 只等值Key {
	int id;
	只等值Key(int id) { this.id = id; }
	@Override
	public boolean equals(Object o) {
		return o instanceof 只等值Key && ((只等值Key) o).id == id;
	}
	@Override
	public String toString() { return "Key(" + id + ")"; }
}

class 完整Key {
	int id;
	完整Key(int id) { this.id = id; }
	@Override
	public boolean equals(Object o) {
		return o instanceof 完整Key && ((完整Key) o).id == id;
	}
	@Override
	public int hashCode() { return Objects.hash(id); }
	@Override
	public String toString() { return "Key(" + id + ")"; }
}
