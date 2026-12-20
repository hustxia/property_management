package com.property_management.print.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 打印线程池：与业务请求线程隔离（PDF 渲染 CPU 密集，避免批量任务拖慢业务接口）。
 * core 4 / max 8 / queue 32，队列满由调用线程执行（背压，不丢任务）。
 */
@Configuration
@EnableScheduling
public class PrintExecutorConfig {

    @Bean("printTaskExecutor")
    public ThreadPoolTaskExecutor printTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(32);
        executor.setThreadNamePrefix("print-task-");
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
