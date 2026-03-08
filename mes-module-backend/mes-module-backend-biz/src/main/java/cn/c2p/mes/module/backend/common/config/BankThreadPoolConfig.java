package cn.c2p.mes.module.backend.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 银行模块线程池配置
 *
 * 优化要点:
 * 1. 所有线程池添加WaitForTasksToCompleteOnShutdown配置
 * 2. 所有线程池添加AwaitTerminationSeconds配置
 * 3. 实现AsyncConfigurer防止SimpleAsyncTaskExecutor
 * 4. 统一线程池参数,避免过大配置
 */
@Configuration
@Slf4j
@EnableAsync
public class BankThreadPoolConfig implements AsyncConfigurer {


    /**
     * 旧版状态查询线程池
     */
    @Bean("oldStatusExecutor")
    public Executor oldStatusExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("oldStatus-handler-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        log.info("✅ 旧版状态查询线程池已初始化");
        return executor;
    }


    /**
     * ✅ 核心配置: 默认异步执行器
     *
     * 作用:
     * 1. 防止使用SimpleAsyncTaskExecutor
     * 2. 为未指定线程池的@Async注解提供默认线程池
     * 3. 确保所有异步任务都使用受控的线程池
     */
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(30);
        executor.setQueueCapacity(100);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("default-async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        log.info("✅ 默认异步执行器已配置,SimpleAsyncTaskExecutor已禁用");
        return executor;
    }

}