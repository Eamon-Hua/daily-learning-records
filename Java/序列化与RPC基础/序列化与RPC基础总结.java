//序列化与 RPC 基础练习：JDK 原生序列化往返、transient 与字节体积对比
//2026.12.29

import java.io.*;
import java.nio.charset.StandardCharsets;

public class 序列化与RPC基础总结 {
	static class RpcRequest implements Serializable {
		private static final long serialVersionUID = 1L;
		String requestId;
		String method;
		String[] args;
		transient String authToken;

		RpcRequest(String requestId, String method, String[] args, String authToken) {
			this.requestId = requestId; this.method = method; this.args = args; this.authToken = authToken;
		}
		public String toString() {
			return "RpcRequest{id=" + requestId + ", method=" + method
				+ ", args=" + String.join(",", args) + ", token=" + authToken + "}";
		}
	}

	public static void main(String[] args) throws Exception {
		RpcRequest req = new RpcRequest("R-1001", "com.lab.queryResult", new String[]{"1001", "2026-12"}, "secret-token");
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try (ObjectOutputStream oos = new ObjectOutputStream(bos)) { oos.writeObject(req); }
		byte[] bytes = bos.toByteArray();

		RpcRequest restored;
		try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
			restored = (RpcRequest) ois.readObject();
		}
		System.out.println("原始对象: " + req);
		System.out.println("反序列化: " + restored);
		System.out.println("JDK 序列化字节数=" + bytes.length + " transient 字段为 null=" + (restored.authToken == null));

		String json = "{\"requestId\":\"R-1001\",\"method\":\"com.lab.queryResult\",\"args\":[\"1001\",\"2026-12\"]}";
		System.out.println("等价 JSON 字节数=" + json.getBytes(StandardCharsets.UTF_8).length);
	}
}
