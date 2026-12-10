//IO 模型的练习：BIO 阻塞演示、NIO 非阻塞与 Selector、概念对照
//2026.12.09

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;

public class IO模型总结 {
	public static void main(String[] args) throws Exception {
		//1. BIO：accept/read 都是阻塞的（这里用本地回环端口演示结构）
		demoBIO();

		System.out.println("-----");
		//2. NIO：Buffer 读写 + 非阻塞标志
		demoNIOBuffer();
		System.out.println("-----");
		//3. Selector 单线程管理多 Channel 的结构
		demoSelector();
		System.out.println("-----");
		//4. 概念对照
		System.out.println("BIO=同步阻塞(一连接一线程) / NIO=同步非阻塞(选择器多路复用) / AIO=异步非阻塞(系统回调)");
	}

	//BIO：一连接一线程，accept 与 read 阻塞
	static void demoBIO() throws Exception {
		System.out.println("BIO: ServerSocket.accept() 阻塞等连接, read() 阻塞等数据 → 一连接一线程");
		ServerSocket server = new ServerSocket(0);   // 0=系统分配端口
		int port = server.getLocalPort();
		Thread client = new Thread(() -> {
			try (Socket s = new Socket("127.0.0.1", port);
				 PrintWriter w = new PrintWriter(s.getOutputStream(), true)) {
				w.println("hello BIO");
			} catch (Exception e) { e.printStackTrace(); }
		});
		client.start();
		Socket s = server.accept();   // 阻塞直到客户端连上
		BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream()));
		System.out.println("BIO 收到: " + r.readLine());
		s.close(); server.close(); client.join();
	}

	//NIO Buffer：flip/clear 的读写切换
	static void demoNIOBuffer() {
		ByteBuffer buf = ByteBuffer.allocate(8);
		buf.put("hi".getBytes());       // 写模式，position=2
		System.out.println("写后 position=" + buf.position() + " limit=" + buf.limit());
		buf.flip();                     // 切读模式：limit=position, position=0
		System.out.println("flip 后 position=" + buf.position() + " limit=" + buf.limit());
		byte[] dst = new byte[buf.remaining()];
		buf.get(dst);                   // 读
		System.out.println("读到: " + new String(dst));
		buf.clear();                    // 切回写模式（不清数据，只重置指针）
		System.out.println("clear 后 position=" + buf.position() + " limit=" + buf.limit());
	}

	//Selector：注册 Channel 到选择器，单线程轮询就绪事件
	static void demoSelector() throws Exception {
		Selector selector = Selector.open();
		ServerSocketChannel ch = ServerSocketChannel.open();
		ch.configureBlocking(false);   // 必须非阻塞才能注册到 Selector
		ch.bind(new java.net.InetSocketAddress(0));
		ch.register(selector, SelectionKey.OP_ACCEPT);
		System.out.println("Selector 注册了 OP_ACCEPT, 一个线程可监听多个 Channel");
		System.out.println("select() 阻塞到有就绪事件, selectedKeys() 返回就绪集合");
		//真正处理需要配合 selector.select() + 遍历 selectedKeys()，此处只演示结构不进入阻塞循环
		selector.close(); ch.close();
	}
}
