package cn.kdaiy.captcha.service;

import cn.kdaiy.common.basic.CacheConstants;

/**
 * 验证码缓存接口
 *
 * @author: nnd
 * @date: 2024/10/9 09:51:48
 * @version: v1.0
 */
public interface CacheService {
    // check校验坐标
    String REDIS_CAPTCHA_KEY = CacheConstants.CAPTCHA_CODE_KEY + "aj:%s";

    // 后台二次校验坐标
    String REDIS_SECOND_CAPTCHA_KEY = CacheConstants.CAPTCHA_CODE_KEY + "aj:second-%s";


    void set(String key, String value, long expiresInSeconds);

    boolean exists(String key);

    void delete(String key);

    String get(String key);

    /**
     * 缓存类型-local/redis/memcache/..
     * 通过java SPI机制，接入方可自定义实现类
     * @return
     */
    String type();

    /***
     *
     * @param key
     * @param val
     * @return
     */
    default Long increment(String key, long val){
        return 0L;
    };

    void setExpire(String key, long l);
}
