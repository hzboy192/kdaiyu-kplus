package cn.kdaiy.captcha.config;

import cn.kdaiy.captcha.service.CacheService;
import cn.kdaiy.captcha.service.impl.RedisCacheServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;

/**
 * 验证码配置
 * 
 */
@Configuration
@ConditionalOnProperty(name = "app.captcha.type", havingValue = "aj")
@Slf4j
public class CaptchaConfig {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Primary
    @Bean(name = "AjCaptchaCacheService")
    @ConditionalOnProperty(name = "app.captcha.cache-type", havingValue = "redis")
    public CacheService captchaCacheService(){
        return new RedisCacheServiceImpl(redisTemplate);
    }
}
