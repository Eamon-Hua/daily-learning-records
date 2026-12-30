# Java 异步编排：CompletableFuture

记于 2026.12.31

## Future 的局限与 CompletableFuture

- `Future.get()` 阻塞调用线程，无法在完成时主动回调，也难以组合多个异步任务的结果。
- `CompletableFuture` 实现 `Future` 与 `CompletionStage`，支持回调、链式变换、异常传播与多任务组合。

## 创建与变换

- 工厂方法：`supplyAsync(Supplier<T>)` 有返回值、`runAsync(Runnable)` 无返回值、`completedFuture(T)` 创建已完成结果；可传入自定义 Executor。
- 变换：`thenApply`（T -> U，有返回）、`thenAccept`（T -> void）、`thenRun`（无参无返回）、`thenCompose`（T -> CompletableFuture<U>，扁平化避免嵌套）、`thenApplyAsync` 等 Async 变体把后续阶段提交到线程池执行。
- 默认异步线程池为 `ForkJoinPool.commonPool()`，线程数默认约为 CPU 核数 - 1；阻塞型 IO 任务应传自定义线程池，防止公共池被占满影响其他任务。

## 组合与异常

| 方法 | 行为 |
|---|---|
| thenCombine(other, fn) | 两个任务都完成后合并结果 |
| allOf(cfs...) | 全部完成返回新 CompletableFuture<Void>，任一失败则整体失败 |
| anyOf(cfs...) | 任一完成即返回其结果 |
| exceptionally(fn) | 仅在前序异常时提供兜底值 |
| handle(fn) | 无论成功或异常都可执行转换，接收 (value, ex) |
| whenComplete(action) | 完成或异常时执行副作用，不改变原结果 |
| orTimeout / completeOnTimeout | JDK9+ 超时控制，超时触发 TimeoutException 或默认值 |

- 异常会沿依赖链向后传播；未捕获的异常在 `get()` 时包装为 ExecutionException。
- `cancel(true)` 对已在池中运行的任务不会强制中断，仅标记为取消并阻止依赖阶段执行。

## 使用注意

- 区分 CPU 密集（线程池大小约等于 CPU 核数）与 IO 密集（可大于核数）的线程池配置。
- 避免在回调链中执行长时阻塞操作；超时时间应小于上游调用超时，留出降级时间。
- 组合多任务时明确各任务的线程池与失败语义，避免一个慢依赖拖垮整条链路。
