//阻塞队列的练习：四组方法对比、ArrayBlockingQueue、LinkedBlockingQueue、生产者消费者
//2026.12.07

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class 阻塞队列总结 {
	public static void main(String[] args) throws Exception {
		//1. 四组方法对比
		BlockingQueue<Integer> q = new ArrayBlockingQueue<>(2);
		q.add(1);                 // 抛异常组：满时抛 IllegalStateException
		boolean ok = q.offer(2);  // 返回特殊值组：满时返回 false
		System.out.println("add/offer 后 size=" + q.size() + " offer(3)=" + q.offer(3));
		System.out.println("peek=" + q.peek() + " poll=" + q.poll() + " 剩余=" + q.size());

		//put/take 阻塞：另起线程往满队列放、从空队列取
		BlockingQueue<Integer> bq = new ArrayBlockingQueue<>(2);
		bq.put(1); bq.put(2);
		new Thread(() -> {
			try { bq.put(3); System.out.println("put(3) 成功(等到空位)"); }
			catch (InterruptedException e) { Thread.currentThread().interrupt(); }
		}).start();
		Thread.sleep(200);
		System.out.println("take=" + bq.take());   // 取走一个，唤醒 put 线程
		Thread.sleep(200);

		//超时 group
		BlockingQueue<Integer> tq = new ArrayBlockingQueue<>(1);
		tq.put(1);
		System.out.println("offer 超时组=" + tq.offer(2, 300, TimeUnit.MILLISECONDS));
		System.out.println("poll 超时组=" + tq.poll(300, TimeUnit.MILLISECONDS));

		System.out.println("-----");
		//2. 生产者消费者
		demoPC();
		System.out.println("-----");
		//3. LinkedBlockingQueue 默认无界
		BlockingQueue<String> lbq = new LinkedBlockingQueue<>();
		for (int i = 0; i < 1000; i++) lbq.offer("item" + i);   // 无界，不会满
		System.out.println("LinkedBlockingQueue 默认无界, size=" + lbq.size());
	}

	static void demoPC() throws Exception {
		BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);
		Thread producer = new Thread(() -> {
			for (int i = 1; i <= 6; i++) {
				try { queue.put(i); System.out.println("生产 " + i); }
				catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			}
		});
		Thread consumer = new Thread(() -> {
			for (int i = 1; i <= 6; i++) {
				try {
					Integer v = queue.take();
					System.out.println("  消费 " + v);
					Thread.sleep(50);
				} catch (InterruptedException e) { Thread.currentThread().interrupt(); }
			}
		});
		producer.start(); consumer.start();
		producer.join(); consumer.join();
		System.out.println("生产者消费者完成, 队列剩余=" + queue.size());
	}
}
