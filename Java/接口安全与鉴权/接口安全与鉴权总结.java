//接口安全与鉴权练习：HMAC-SHA256 请求签名、时间戳窗口与 nonce 防重放
//2026.12.28

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class 接口安全与鉴权总结 {
	static final String SECRET = "local-test-secret-key";

	static String hmacSha256(String data, String secret) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
	}

	static String canonical(String method, String path, long ts, String nonce, String body) {
		return method.toUpperCase() + "\n" + path + "\n" + ts + "\n" + nonce + "\n" + body;
	}

	static class ApiVerifier {
		final long windowMs;
		final Set<String> usedNonce = new HashSet<>();
		ApiVerifier(long windowMs) { this.windowMs = windowMs; }

		synchronized boolean verify(String method, String path, long ts, String nonce, String body, String sign) throws Exception {
			long now = System.currentTimeMillis();
			if (Math.abs(now - ts) > windowMs) return false;
			if (!usedNonce.add(nonce)) return false;
			String expected = hmacSha256(canonical(method, path, ts, nonce, body), SECRET);
			return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), sign.getBytes(StandardCharsets.UTF_8));
		}
	}

	public static void main(String[] args) throws Exception {
		ApiVerifier verifier = new ApiVerifier(5 * 60 * 1000L);
		long ts = System.currentTimeMillis();
		String nonce = "N-" + UUID.randomUUID();
		String body = "{\"orderId\":1001}";
		String sign = hmacSha256(canonical("POST", "/api/orders", ts, nonce, body), SECRET);

		System.out.println("正常签名验证=" + verifier.verify("POST", "/api/orders", ts, nonce, body, sign));
		System.out.println("重放相同 nonce=" + verifier.verify("POST", "/api/orders", ts, nonce, body, sign));

		String nonce2 = "N-" + UUID.randomUUID();
		System.out.println("篡改请求体=" + verifier.verify("POST", "/api/orders", ts, nonce2, "{\"orderId\":1002}", sign));

		String nonce3 = "N-" + UUID.randomUUID();
		System.out.println("过期时间戳=" + verifier.verify("POST", "/api/orders", ts - 10 * 60 * 1000L, nonce3, body, sign));
	}
}
