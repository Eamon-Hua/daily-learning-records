//NIO 三大组件的练习：Channel 文件复制、Buffer 状态切换、Selector 注册与事件
//2026.12.09

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;

public class NIO三大组件总结 {
	public static void main(String[] args) throws Exception {
		//1. Channel + Buffer：文件复制
		demoChannelBuffer();
		System.out.println("-----");
		//2. Buffer 四属性与状态切换
		demoBufferState();
		System.out.println("-----");
		//3. Selector 注册 Channel 与事件
		demoSelector();
	}

	static void demoChannelBuffer() throws Exception {
		Path src = Files.createTempFile("nio_src", ".txt");
		Path dst = Files.createTempFile("nio_dst", ".txt");
		Files.write(src, "NIO channel buffer demo".getBytes());

		try (FileChannel in = new FileInputStream(src.toFile()).getChannel();
			 FileChannel out = new FileOutputStream(dst.toFile()).getChannel()) {
			ByteBuffer buf = ByteBuffer.allocate(8);
			int len;
			while ((len = in.read(buf)) != -1) {
				buf.flip();        // 写模式切读模式
				out.write(buf);
				buf.clear();       // 切回写模式
			}
		}
		System.out.println("Channel 复制完成: " + new String(Files.readAllBytes(dst)));
		//transferTo 零拷贝（大文件更高效）
		try (FileChannel in = FileChannel.open(src);
			 FileChannel out = new FileOutputStream(dst.toFile()).getChannel()) {
			in.transferTo(0, in.size(), out);
		}
		System.out.println("transferTo 零拷贝复制字节数=" + Files.size(dst));
		Files.deleteIfExists(src); Files.deleteIfExists(dst);
	}

	static void demoBufferState() {
		ByteBuffer buf = ByteBuffer.allocate(10);
		System.out.println("初始: capacity=" + buf.capacity() + " position=" + buf.position() + " limit=" + buf.limit());
		buf.put("abc".getBytes());
		System.out.println("put 后: position=" + buf.position() + " limit=" + buf.limit());
		buf.mark();                       // 标记当前位置
		buf.put("de".getBytes());
		buf.reset();                      // 回到 mark
		System.out.println("mark/reset 后 position=" + buf.position());
		buf.flip();
		System.out.println("flip 后: position=" + buf.position() + " limit=" + buf.limit() + " remaining=" + buf.remaining());
		byte[] dst = new byte[buf.remaining()];
		buf.get(dst);
		System.out.println("读到: " + new String(dst));
		buf.clear();
		System.out.println("clear 后: position=" + buf.position() + " limit=" + buf.limit());
	}

	static void demoSelector() throws Exception {
		Selector selector = Selector.open();
		ServerSocketChannel server = ServerSocketChannel.open();
		server.configureBlocking(false);   // 注册到 Selector 必须非阻塞
		server.bind(new java.net.InetSocketAddress(0));
		SelectionKey key = server.register(selector, SelectionKey.OP_ACCEPT);
		System.out.println("注册: " + server.getLocalAddress()
			+ " 关注 OP_ACCEPT=" + ((key.interestOps() & SelectionKey.OP_ACCEPT) != 0));
		System.out.println("select() 会阻塞到有关注事件发生; selectedKeys 返回就绪集合");
		selector.close(); server.close();
	}
}
