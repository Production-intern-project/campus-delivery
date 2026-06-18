package com.campus.delivery.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

/**
 * 本地缓存配置 (Caffeine 二级缓存，纳秒级响应热点数据)
 * <p>
 * 与 Redis 形成「本地 + 分布式」二级缓存:
 *  - Caffeine: 进程内缓存，命中后纳秒返回，避免 Redis 网络往返
 *  - Redis:    跨进程共享缓存，保证多实例一致
 */
@Configuration
public class CacheConfig {

    public static final String CACHE_BUILDINGS = "buildings";
    public static final String CACHE_ROADS = "roads";
    public static final String CACHE_DISHES = "dishes";
    public static final String CACHE_CAFETERIAS = "cafeterias";

    @Bean
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(Caffeine.newBuilder()
                // 写入 30 分钟后过期
                .expireAfterWrite(30, TimeUnit.MINUTES)
                // 初始容量
                .initialCapacity(100)
                // 最大缓存条数
                .maximumSize(10_000));
        // 允许运行时动态创建缓存名
        manager.setAllowNullValues(false);
        return manager;
    }
}
