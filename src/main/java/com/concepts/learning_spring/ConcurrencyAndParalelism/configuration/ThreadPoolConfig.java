package com.concepts.learning_spring.ConcurrencyAndParalelism.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadPoolConfig {

    @Bean
    public ExecutorService taskExecutor() {
        System.out.println("taskExecutor luqui");
        int cores = Runtime.getRuntime().availableProcessors();
        return Executors.newFixedThreadPool(2); // Solo 1 thread para ver la diferencia
    }
}