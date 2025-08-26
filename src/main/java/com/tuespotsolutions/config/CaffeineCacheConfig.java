package com.tuespotsolutions.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CaffeineCacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // Create a CaffeineCacheManager for multiple caches
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("jobTitles", "locations");

        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(24, TimeUnit.HOURS)  // Set TTL to 24 hours
                .maximumSize(1000));                   // Optional: Limit cache size to 1000 entries

        return cacheManager;
    }
}
