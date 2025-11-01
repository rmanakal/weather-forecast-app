package com.weather.service;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CacheService {

    private final CacheManager cacheManager;

    public CacheService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public boolean isCached(String cacheName, String key) {
        return Optional.ofNullable(cacheManager.getCache(cacheName))
                .map(cache -> cache.get(key))
                .isPresent();
    }

    public void evictCache(String cacheName, String key) {
        Optional.ofNullable(cacheManager.getCache(cacheName))
                .ifPresent(cache -> cache.evict(key));
    }

    public void clearCache(String cacheName) {
        Optional.ofNullable(cacheManager.getCache(cacheName))
                .ifPresent(Cache::clear);
    }

    public Cache getCache(String cacheName) {
        return cacheManager.getCache(cacheName);
    }
}