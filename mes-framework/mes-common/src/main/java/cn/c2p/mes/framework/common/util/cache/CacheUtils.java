package cn.c2p.mes.framework.common.util.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class CacheUtils {

    /**
     * 根据CPU核心数动态计算线程池大小
     */
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();

    // 核心线程数 = CPU核心数,最小4,最大16
    private static final int CACHE_REFRESH_CORE_POOL_SIZE =
            Integer.getInteger("cache.refresh.core.pool.size",
                    Math.max(4, Math.min(CPU_COUNT, 16)));

    // 最大线程数 = 核心线程数 * 2
    private static final int CACHE_REFRESH_MAX_POOL_SIZE =
            Integer.getInteger("cache.refresh.max.pool.size",
                    CACHE_REFRESH_CORE_POOL_SIZE * 2);

    // 队列容量 = 最大线程数 * 50
    private static final int CACHE_REFRESH_QUEUE_CAPACITY =
            Integer.getInteger("cache.refresh.queue.capacity",
                    CACHE_REFRESH_MAX_POOL_SIZE * 50);

    /**
     * 全局共享的缓存刷新线程池
     */
    private static final ThreadPoolExecutor CACHE_REFRESH_EXECUTOR;

    static {
        CACHE_REFRESH_EXECUTOR = new ThreadPoolExecutor(
                CACHE_REFRESH_CORE_POOL_SIZE,
                CACHE_REFRESH_MAX_POOL_SIZE,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(CACHE_REFRESH_QUEUE_CAPACITY),
                new ThreadFactory() {
                    private final AtomicInteger threadNumber = new AtomicInteger(1);
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "cache-refresh-" + threadNumber.getAndIncrement());
                        t.setDaemon(true);
                        return t;
                    }
                },
                new RejectedExecutionHandler() {
                    @Override
                    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                        // ✅ 自定义拒绝策略:记录告警后由调用线程执行
                        log.warn("缓存刷新线程池队列已满! 活跃线程:{}, 队列大小:{}, 总任务数:{}",
                                executor.getActiveCount(),
                                executor.getQueue().size(),
                                executor.getTaskCount());

                        // 由调用线程执行(阻塞刷新)
                        if (!executor.isShutdown()) {
                            r.run();
                        }
                    }
                }
        );

        log.info("缓存刷新线程池已初始化 - CPU核数:{}, 核心线程:{}, 最大线程:{}, 队列容量:{}",
                CPU_COUNT,
                CACHE_REFRESH_CORE_POOL_SIZE,
                CACHE_REFRESH_MAX_POOL_SIZE,
                CACHE_REFRESH_QUEUE_CAPACITY);

        // JVM关闭时优雅关闭线程池
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("正在关闭缓存刷新线程池...");
            CACHE_REFRESH_EXECUTOR.shutdown();
            try {
                if (!CACHE_REFRESH_EXECUTOR.awaitTermination(30, TimeUnit.SECONDS)) {
                    log.warn("缓存刷新线程池未能在30秒内关闭,强制关闭");
                    CACHE_REFRESH_EXECUTOR.shutdownNow();
                }
            } catch (InterruptedException e) {
                CACHE_REFRESH_EXECUTOR.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }, "cache-refresh-shutdown"));
    }

    public static <K, V> LoadingCache<K, V> buildAsyncReloadingCache(Duration duration, CacheLoader<K, V> loader) {
        return CacheBuilder.newBuilder()
                .refreshAfterWrite(duration)
                .build(CacheLoader.asyncReloading(loader, CACHE_REFRESH_EXECUTOR));
    }

    public static <K, V> LoadingCache<K, V> buildCache(Duration duration, CacheLoader<K, V> loader) {
        return CacheBuilder.newBuilder().refreshAfterWrite(duration).build(loader);
    }

    /**
     * 获取线程池统计信息(供监控使用)
     */
    public static String getThreadPoolStats() {
        return String.format(
                "CacheRefreshPool[active=%d, queued=%d, completed=%d, total=%d, poolSize=%d/%d]",
                CACHE_REFRESH_EXECUTOR.getActiveCount(),
                CACHE_REFRESH_EXECUTOR.getQueue().size(),
                CACHE_REFRESH_EXECUTOR.getCompletedTaskCount(),
                CACHE_REFRESH_EXECUTOR.getTaskCount(),
                CACHE_REFRESH_EXECUTOR.getPoolSize(),
                CACHE_REFRESH_EXECUTOR.getMaximumPoolSize()
        );
    }
}