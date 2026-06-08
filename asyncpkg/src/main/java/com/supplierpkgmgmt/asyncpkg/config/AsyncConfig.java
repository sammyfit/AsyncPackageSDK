package com.supplierpkgmgmt.asyncpkg.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Thread pool backing the {@code @Async} package generation so the POST endpoint can
 * return {@code ACCEPTED} immediately while the heavy work runs in the background.
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "packageTaskExecutor")
    public Executor packageTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("pkg-gen-");
        executor.initialize();
        return executor;
    }
}
