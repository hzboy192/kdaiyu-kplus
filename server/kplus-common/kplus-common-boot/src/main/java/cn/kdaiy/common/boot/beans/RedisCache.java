package cn.kdaiy.common.boot.beans;

import cn.hutool.core.lang.Assert;
import cn.kdaiy.common.basic.CacheConstants;
import com.alibaba.fastjson2.JSONObject;
import lombok.Getter;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.redis.core.BoundSetOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * redis 客户端
 *
 * @author: PengHao
 * @date: 2023/8/8 09:14:03
 * @version: v1.0
 */
@Component
@Getter
@DependsOn("appConfig")
public class RedisCache {
    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取Hash中的数据
     */
    public <T> T getHashObject(String key, String hashKey, Class<T> clazz){
        Object v = redisTemplate.opsForHash().get(key, hashKey);
        if (v == null)
            return null;
        JSONObject userJson = (JSONObject) v;
        return userJson.toJavaObject(clazz);
    }

    public void putHashObject(String key, String hashKey, Object val){
        redisTemplate.opsForHash().put(key, hashKey, val);
    }

    public Long delHashObject(String key, Object... hashKey) {
        return redisTemplate.opsForHash().delete(key, hashKey);
    }

    public Boolean delete(String ...key){
        Assert.notNull(key);
        if (key.length == 1){
            return redisTemplate.delete(key[0]);
        } else {
            return Optional.ofNullable(redisTemplate.delete(Arrays.asList(key)))
                    .map(count -> count > 0L)
                    .orElse(false);
        }
    }

    public Boolean delete(Collection<String> keys) {
        return Optional.ofNullable(redisTemplate.delete(keys))
                .map(count -> count > 0L)
                .orElse(false);
    }

    public Boolean expire(String key,long time){
        return redisTemplate.expire(key, time, TimeUnit.MINUTES);
    }

    public Long getExpire(String key) {
        Assert.notNull(key);
        return redisTemplate.getExpire(key);
    }

    public void put(String key, Object value){
        redisTemplate.opsForValue().set(key, value);
    }

    public void put(String key, Object value, Duration duration){
        redisTemplate.opsForValue().set(key, value, duration);
    }

    /**
     * 获取缓存数据并转换成需要的类型，未做序列化的默认采用JSONObject
     */
    @SuppressWarnings("unchecked")
    public <T> T get(final String key){
        ValueOperations<String, Object> operation = redisTemplate.opsForValue();
        return (T) operation.get(key);
    }

    /**
     * 获取指定键的值，如果值不存在则返回默认值。
     *
     * @param key          要获取的值的键，不可为null。
     * @param defaultValue 如果指定键不存在时要返回的默认值。
     * @return 指定键的值，如果键不存在则返回默认值。
     */
    public <T> T get(final String key, T defaultValue) {
        T val = get(key);
        return val == null ? defaultValue : val;
    }

    /**
     * 获取系统参数缓存数据，提供默认值
     */
    public <T> T getSysConfig(final String key, T defaultValue) {
        return get(CacheConstants.SYS_CONFIG_KEY + key, defaultValue);
    }

    /**
     * 获取系统参数缓存数据
     */
    public <T> T getSysConfig(final String key) {
        return get(CacheConstants.SYS_CONFIG_KEY + key);
    }

    /**
     * 获取系统字典缓存数据
     */
    public <T> T getSysDict(final String key) {
        return get(CacheConstants.SYS_DICT_KEY + key);
    }

    /**
     * 获取缓存数据，json对象反序列化成对于的java对象
     */
    public <T> T get(String key, Class<T> clazz) {
        Object obj = get(key);
        if (obj == null) {
            return null;
        }
        return JSONObject.parseObject(obj.toString(), clazz);
    }

    public void putList(String key, Object ...value){
        redisTemplate.opsForList().rightPushAll(key, value);
    }

    public List<?> getList(String key, int count){
        return redisTemplate.opsForList().rightPop(key, count);
    }

    /**
     * 分页查询
     */
    public <T> List<?> getList(final String key, int start, int end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    public Boolean hasKey(String key){
        return redisTemplate.hasKey(key);
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getList(final String key)
    {
        return (List<T>) redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * 缓存Set
     *
     * @param key 缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    @SuppressWarnings("unchecked")
    public <T> BoundSetOperations<String, T> setHashSet(final String key, final Set<T> dataSet)
    {
        BoundSetOperations<String, Object> setOperation = redisTemplate.boundSetOps(key);
        for (T t : dataSet) {
            setOperation.add(t);
        }
        return (BoundSetOperations<String, T>) setOperation;
    }

    /**
     * 获得缓存的set
     *
     * @param key 缓存的键值
     */
    @SuppressWarnings("unchecked")
    public <T> Set<T> getHashSet(final String key)
    {
        return (Set<T>) redisTemplate.opsForSet().members(key);
    }

    /**
     *
     * 缓存Map
     */
    public <T> void setMap(final String key, final Map<String, T> dataMap)
    {
        if (dataMap != null) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 获得缓存的Map
     */
    public Map<Object, Object> getMap(final String key)
    {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 让指定的Key自增
     *
     * @param key           缓存Key
     * @param expireSeconds 缓存时间
     * @return Long
     */
    public Long increment(final String key, long expireSeconds) {
        Long afterValue = increment(key);
        redisTemplate.expire(key, expireSeconds, TimeUnit.SECONDS);
        return afterValue;
    }

    /**
     * 让指定的Key自增
     *
     * @param key 缓存Key
     * @return Long
     */
    public Long increment(final String key) {
        return redisTemplate.opsForValue().increment(key);
    }


    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(final String pattern)
    {
        return redisTemplate.keys(pattern);
    }
}
