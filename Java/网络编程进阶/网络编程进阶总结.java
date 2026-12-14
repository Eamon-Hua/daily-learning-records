//网络编程进阶的练习：长度字段方案解决 TCP 粘包拆包、HTTP 报文格式解析
//2026.12.10

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class 网络编程进阶总结 {
	public static void main(String[] args) throws Exception {
		//1. 长度字段编解码：解决粘包/拆包
		demoLengthField();
		System.out.println("-----");
		//2. 多条消息粘在一个 TCP 包里，按长度逐个拆出
		demoStickyPackage();
		System.out.println("-----");
		//3. HTTP 请求报文格式
		demoHttpRequest();
	}

	//长度字段方案：4 字节长度头 + 消息体
	static void demoLengthField() throws Exception {
		String msg = "你好 TCP";
		byte[] body = msg.getBytes(StandardCharsets.UTF_8);
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		DataOutputStream dos = new DataOutputStream(bos);
		dos.writeInt(body.length);     // 4 字节长度头
		dos.write(body);
		dos.flush();
		byte[] packet = bos.toByteArray();
		System.out.println("发送包字节数=" + packet.length + " (4 字节头 + " + body.length + " 字节体)");

		//接收端：先读长度，再按长度读消息体（readFully 保证读满）
		DataInputStream dis = new DataInputStream(new ByteArrayInputStream(packet));
		int len = dis.readInt();
		byte[] recv = new byte[len];
		dis.readFully(recv);
		System.out.println("解出消息=" + new String(recv, StandardCharsets.UTF_8));
	}

	//粘包：三条消息连在一起，接收端按长度字段逐个切开
	static void demoStickyPackage() throws Exception {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		DataOutputStream dos = new DataOutputStream(bos);
		String[] msgs = {"第一条", "第二条消息长一些", "第三条"};
		for (String m : msgs) {
			byte[] body = m.getBytes(StandardCharsets.UTF_8);
			dos.writeInt(body.length);
			dos.write(body);
		}
		dos.flush();
		byte[] sticky = bos.toByteArray();   // 一次 read 可能读到全部三条

		//按长度拆包
		DataInputStream dis = new DataInputStream(new ByteArrayInputStream(sticky));
		int count = 0;
		while (dis.available() > 0) {
			int len = dis.readInt();
			byte[] body = new byte[len];
			dis.readFully(body);
			System.out.println("拆出第" + (++count) + "条: " + new String(body, StandardCharsets.UTF_8));
		}
		System.out.println("粘包拆出 " + count + " 条消息");
	}

	//HTTP 请求报文格式
	static void demoHttpRequest() {
		String body = "{\"name\":\"张三\"}";
		String request = "POST /api/user HTTP/1.1\r\n"
			+ "Host: localhost:8080\r\n"
			+ "Content-Type: application/json\r\n"
			+ "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n"
			+ "Connection: keep-alive\r\n"
			+ "\r\n"
			+ body;
		System.out.println("HTTP 请求报文:\n" + request.replace("\r\n", "\\r\\n\n"));
		System.out.println("结构: 请求行 + 请求头 + 空行(\\r\\n\\r\\n) + 请求体");
	}
}
