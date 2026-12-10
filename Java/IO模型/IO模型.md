# Java IO 模型：BIO/NIO/AIO 与同步异步、阻塞非阻塞

记于 2026.12.09

先厘清同步/异步、阻塞/非阻塞两组概念，再对应到 BIO、NIO、AIO 三种模型。

## 两组概念

- **同步 vs 异步**：关注"消息通知机制"——同步是调用者主动等待/轮询结果；异步是被调用者完成后主动回调通知调用者。
- **阻塞 vs 非阻塞**：关注"调用者等结果时的状态"——阻塞是挂起线程什么都做不了；非阻塞是立即返回，线程可去做别的事（但要轮询看结果）。

组合出四种：同步阻塞、同步非阻塞、异步阻塞（少用）、异步非阻塞。

## BIO（Blocking IO，同步阻塞）

一个连接一个线程。`ServerSocket.accept()` 阻塞，读写 `InputStream.read()` 也阻塞。

```java
ServerSocket server = new ServerSocket(8080);
while (true) {
    Socket socket = server.accept();          // 阻塞等待连接
    new Thread(() -> {
        int len; byte[] buf = new byte[1024];
        while ((len = socket.getInputStream().read(buf)) != -1) {  // 阻塞等待数据
            // 处理
        }
    }).start();
}
```

优点简单；缺点高并发下线程数暴涨，C10K 问题。线程切换和内存开销大。适合连接数少且固定的场景。

## NIO（Non-blocking IO，同步非阻塞）

一个线程可处理多个连接（多路复用）。基于 Channel、Buffer、Selector：一个 Selector 监听多个 Channel，哪个就绪就处理哪个。

```java
Selector selector = Selector.open();
ServerSocketChannel ch = ServerSocketChannel.open();
ch.configureBlocking(false);                       // 非阻塞
ch.register(selector, SelectionKey.OP_ACCEPT);
while (true) {
    selector.select();                             // 阻塞到有就绪事件
    for (SelectionKey key : selector.selectedKeys()) {
        if (key.isAcceptable()) { /* 接受连接 */ }
        if (key.isReadable()) { /* 读数据 */ }
    }
    selector.selectedKeys().clear();
}
```

read/write 是非阻塞的（读不到数据立即返回 0），所以不会卡在单个连接上；线程靠 select() 阻塞等待就绪事件。一个线程管理大量连接。Netty 基于 NIO。

## AIO（Asynchronous IO，异步非阻塞）

也叫 NIO.2（Java 1.7 引入）。真正异步：发起读写后立即返回，操作系统完成操作后主动回调 CompletionHandler。

```java
AsynchronousServerSocketChannel server = AsynchronousServerSocketChannel.open();
server.accept(null, new CompletionHandler<AsynchronousSocketChannel, Void>() {
    public void completed(AsynchronousSocketChannel ch, Void att) { /* 完成回调 */ }
    public void failed(Throwable exc, Void att) { }
});
```

不需要线程轮询 select，操作系统帮你做完再通知。但 Linux 下 AIO 支持不完善，实际用得少，主流仍是 NIO/Netty。

## 对比总结

| 模型 | 阻塞性 | 线程模型 | 适用 |
|---|---|---|---|
| BIO | 同步阻塞 | 一连接一线程 | 低并发、简单 |
| NIO | 同步非阻塞 | 一线程多连接（选择器） | 高并发，主流 |
| AIO | 异步非阻塞 | 系统完成回调 | 连接多且长，Linux 支持有限 |

## 常见概念辨析

- **阻塞/非阻塞**：数据没准备好时，调用是挂起等待还是立即返回。
- **同步/异步**：数据准备好后，是调用者自己来读（同步，NIO 仍需自己 read）还是系统把数据送到调用者（异步，AIO 回调时数据已就绪）。

所以 BIO 是同步阻塞，NIO 是同步非阻塞，AIO 是异步非阻塞。
