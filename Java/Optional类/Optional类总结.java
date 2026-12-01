//Optional 类的练习，创建、取值、链式转换、使用边界
//2026.11.30

import java.util.Optional;

public class Optional类总结 {
	public static void main(String[] args) {
		//三种创建
		Optional<String> o1 = Optional.of("abc");
		Optional<String> o2 = Optional.<String>ofNullable(null);
		Optional<String> o3 = Optional.empty();
		System.out.println("of:" + o1 + " ofNullable(null):" + o2 + " empty:" + o3);

		//of 传 null 抛 NPE
		try {
			Optional.of(null);
		} catch (NullPointerException e) {
			System.out.println("of(null) 抛 NPE");
		}

		//get 空对象抛 NoSuchElementException
		try {
			o2.get();
		} catch (Exception e) {
			System.out.println("空 get:" + e.getClass().getSimpleName());
		}

		//orElse 与 orElseGet 的差别：有值时 orElse 的默认参数仍然先求值，orElseGet 不执行
		String a = o1.orElse(默认值());
		String b = o1.orElseGet(Optional类总结::默认值);
		System.out.println("orElse:" + a + " orElseGet:" + b);

		//orElseThrow
		try {
			o2.orElseThrow(() -> new IllegalStateException("值不存在"));
		} catch (IllegalStateException e) {
			System.out.println("orElseThrow:" + e.getMessage());
		}

		//链式 map + filter + orElse
		Optional<String> name = Optional.of("zhangsan");
		String 处理后 = name.map(String::toUpperCase)
			.filter(s -> s.length() > 4)
			.orElse("无名");
		System.out.println("链式:" + 处理后);

		//map 返回 null 自动变 empty
		System.out.println("map 返回 null:" + name.map(s -> (String) null).isPresent());

		//嵌套对象取值链
		Optional<User> user = Optional.of(new User("张三", new Address("南京")));
		String city = user.map(User::getAddress)
			.map(Address::getCity)
			.orElse("未知");
		System.out.println("嵌套取值:" + city);

		//空用户走 orElse
		Optional<User> nobody = Optional.empty();
		System.out.println("空用户城市:" + nobody.map(User::getAddress).map(Address::getCity).orElse("未知"));

		//ifPresent / ifPresentOrElse
		name.ifPresent(v -> System.out.println("ifPresent:" + v));
		nobody.ifPresentOrElse(
			v -> System.out.println("有值:" + v),
			() -> System.out.println("ifPresentOrElse:没有用户")
		);

		//isPresent / isEmpty
		System.out.println("isPresent:" + name.isPresent() + " isEmpty:" + o2.isEmpty());

		//基本类型 OptionalInt
		java.util.OptionalInt oi = java.util.stream.IntStream.of(3, 7).max();
		System.out.println("OptionalInt:" + oi.getAsInt());
	}

	static String 默认值() {
		System.out.println("  （默认值方法被执行）");
		return "default";
	}
}

class User {
	String name;
	Address address;
	User(String name, Address address) { this.name = name; this.address = address; }
	Address getAddress() { return address; }
	public String toString() { return name; }
}

class Address {
	String city;
	Address(String city) { this.city = city; }
	String getCity() { return city; }
}
