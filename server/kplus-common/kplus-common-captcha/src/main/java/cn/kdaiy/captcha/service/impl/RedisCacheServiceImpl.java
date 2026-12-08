package cn.kdaiy.captcha.service.impl;

import cn.kdaiy.captcha.service.CacheService;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * redis缓存验证码
 * 
 * 实现Aj框架缓存接口，通过spi配置
 *
 * @author: nnd
 * @date: 2024/10/9 15:56:09
 * @version: v1.0
 */
public class RedisCacheServiceImpl implements CacheService {

    private RedisTemplate redisTemplate;

    public RedisCacheServiceImpl(RedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String type() {
        return "redis";
    }

    @Override
    public void set(String key, String value, long expiresInSeconds) {
        redisTemplate.opsForValue().set(key, value, expiresInSeconds, TimeUnit.SECONDS);
    }

    @Override
    public boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public String get(String key) {
        Object val = redisTemplate.opsForValue().get(key);
        return val == null ? null : val.toString();
    }

    @Override
    public Long increment(String key, long val) {
        return redisTemplate.opsForValue().increment(key,val);
    }

    @Override
    public void setExpire(String key, long l) {
        redisTemplate.expire(key, l, TimeUnit.SECONDS);
    }

    public void setRedisTemplate(RedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
}
