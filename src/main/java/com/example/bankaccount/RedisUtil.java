package com.example.bankaccount;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类（银行项目通用）
 */
@Component
public class RedisUtil {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 存入缓存（带过期时间）
     * @param key 键（规范：业务前缀+唯一标识，如account:balance:1001）
     * @param value 值
     * @param timeout 过期时间（秒）
     */
    public void setCacheObject(String key, Object value, Integer timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 获取缓存
     */
    public Object getCacheObject(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存
     */
    public void deleteObject(String key) {
        redisTemplate.delete(key);
    }
}