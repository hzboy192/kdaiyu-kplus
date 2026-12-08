package cn.kdaiy.captcha.service;

import cn.kdaiy.common.boot.core.service.SysCaptchaService;

import java.util.Properties;

/**
 * 验证码服务接口
 *
 * @author: nnd
 * @date: 2024/10/9 09:51:14
 * @version: v1.0
 */
public interface CaptchaService extends SysCaptchaService {
    /**
     * 配置初始化
     */
    void init(Properties config);

    /***
     * 验证码类型
     * 通过java SPI机制，接入方可自定义实现类，实现新的验证类型
     * @return 验证码类型
     */
    String captchaType();

    /**
     * 历史资源清除(过期的图片文件，生成的临时图片...)
     * @param config 配置项 控制资源清理的粒度
     */
    void destroy(Properties config);

    void setCacheService(CacheService cacheService);
}
