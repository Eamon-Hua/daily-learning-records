# Java NIO 三大组件：Channel、Buffer、Selector

记于 2026.12.09

NIO 的三大核心组件：Channel（通道）读写数据、Buffer（缓冲区）承载数据、Selector（选择器）实现多路复用。

## Channel（通道）

类似传统 IO 的流，但双向（可读可写），且必须配合 Buffer 使用（数据不能直接写在 Channel 上，要通过 Buffer 中转）。

主要实现：
- **FileChannel**：文件读写。
- **SocketChannel**：TCP 客户端通道。
- **ServerSocketChannel**：TCP 服务端通道，accept() 返回 SocketChannel。
- **DatagramChannel**：UDP 通道。

```java
//文件复制：通过 Buffer 中转
try (FileChannel in = new FileInputStream("a.txt").getChannel();
     FileChannel out = new FileOutputStream("b.txt").getChannel()) {
    ByteBuffer buf = ByteBuffer.allocate(1024);
    while (in.read(buf) != -1) {
        buf.flip();          // 读模式
        out.write(buf);
        buf.clear();        // 写模式
    }
}
```

零拷贝：`transferTo()` / `transferFrom()` 可在 Channel 间直接传输，减少用户态与内核态的数据拷贝。

## Buffer（缓冲区）

本质是可读写的一块内存数组，有四个核心属性：

- **capacity**：容量，创建时固定。
- **limit**：当前可读/可写的边界。
- **position**：当前读写位置。
- **mark**：标记，可 `reset()` 回退到标记位置。

读写切换（重要）：
- 初始写模式：position=0, limit=capacity。
- `put()` 写入，position 后移。
- `flip()`：切到读模式，limit=position, position=0。
- `get()` 读取，position 后移。
- `clear()`：切回写模式，position=0, limit=capacity（不清数据）。
- `compact()`：把未读完的数据移到开头，切回写模式。

```java
ByteBuffer buf = ByteBuffer.allocate(1024);   // 堆内缓冲
buf.put("abc".getBytes());
buf.flip();
while (buf.hasRemaining()) System.out.print((char) buf.get());
```

类型：ByteBuffer、CharBuffer、IntBuffer、LongBuffer 等。还有 DirectByteBuffer（堆外内存，减少拷贝，适合大 IO，但分配回收成本高）。

## Selector（选择器）

多路复用器：一个 Selector 可监听多个 Channel 的指定事件（OP_ACCEPT、OP_CONNECT、OP_READ、OP_WRITE）。哪个 Channel 就绪，select() 就返回那些 Channel，线程逐个处理——用一个线程管理成百上千连接。

```java
Selector selector = Selector.open();
ServerSocketChannel server = ServerSocketChannel.open();
server.configureBlocking(false);                    // 非阻塞
server.register(selector, SelectionKey.OP_ACCEPT);

while (true) {
    int n = selector.select();                      // 阻塞到有就绪事件
    if (n == 0) continue;
    Set<SelectionKey> keys = selector.selectedKeys();
    Iterator<SelectionKey> it = keys.iterator();
    while (it.hasNext()) {
        SelectionKey key = it.next();
        it.remove();                                // 必须移除，避免重复处理
        if (key.isAcceptable()) {
            SocketChannel c = ((ServerSocketChannel) key.channel()).accept();
            c.configureBlocking(false);
            c.register(selector, SelectionKey.OP_READ);
        } else if (key.isReadable()) {
            // 读数据，注意处理半包/粘包
        }
    }
}
```

SelectionKey 代表 Channel 与 Selector 的注册关系，可通过 `attachment()` 携带附加对象（如缓冲区）。

## 三者关系

Channel 是数据源/目的地，Buffer 是数据中转站，Selector 是调度器（让单线程高效管理多 Channel）。读：Channel → Buffer；写：Buffer → Channel。Selector 决定先处理哪个 Channel。

## 注意点

- 注册到 Selector 的 Channel 必须设为非阻塞。
- 处理完 SelectionKey 要 `it.remove()`，否则下次 select() 会重复返回。
- NIO 是同步非阻塞——数据准备好后仍需自己调用 read 读，不像 AIO 系统直接把数据交给回调。
- TCP 是字节流，一次 read 可能读到半个包或多个包，要自己处理粘包/拆包（业务层定义协议：定长、分隔符、长度字段）。
