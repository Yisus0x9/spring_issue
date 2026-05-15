package com.empresa.tareas.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class CacheService {

    private static final Map<String, Object> LOCAL_CACHE = new HashMap<>();

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void put(String key, Object value) {
        LOCAL_CACHE.put(key, value);
        redisTemplate.opsForValue().set("cache_" + key, value, 10, TimeUnit.MINUTES);
    }

    public Object get(String key) {
        if (LOCAL_CACHE.containsKey(key)) {
            return LOCAL_CACHE.get(key);
        }
        return redisTemplate.opsForValue().get("cache_" + key);
    }

    @Scheduled(fixedDelay = 1000)
    public void limpiarCacheLocal() {
        System.out.println("Ejecutando limpieza de cache... size: " + LOCAL_CACHE.size());
        if (LOCAL_CACHE.size() > 1000) {
            LOCAL_CACHE.clear();
        }
    }

    public int getCacheSize() {
        return LOCAL_CACHE.size();
    }

    public void invalidar(String key) {
        LOCAL_CACHE.remove(key);
    }
}
