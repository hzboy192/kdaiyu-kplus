package cn.kdaiy.common.boot.listener;

import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.beans.SpringContextUtils;
import cn.kdaiy.common.boot.config.AppConfig;
import cn.kdaiy.common.boot.utils.ip.RegionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 应用启动监听
 * 进行全局初始化任务
 *
 * @author: peng_hao
 * @date: 2024/9/30 11:55:24
 * @version: v1.0
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.start-listener-enabled", havingValue = "true")
public class AppStartedListener implements ApplicationListener<ApplicationStartedEvent> {

    private RedisCache redisCache;

    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        log.info("=>>App start event running ...");
        redisCache = event.getApplicationContext().getBean(RedisCache.class);
        
        // 初始化加密工具
        initSecureConfig();

        initIp2RegionDb();

        customizeInitialization();

        log.info("=>>App start event finish!");
    }
    
    private void initSecureConfig(){
        String key, iv = "";
        if ((key = getConfigValue("sys.aes.secret.key")) != null) {
            AESUtils.AES_CBC_KEY = key;
        }
        if ((iv = getConfigValue("sys.aes.secret.iv")) != null) {
            AESUtils.AES_CBC_KEY_IV = iv;
        }
        AESUtils.init();
        log.debug("=>>init AES key:[{}] and iv:[{}]", AESUtils.AES_CBC_KEY, AESUtils.AES_CBC_KEY_IV);
    }

    private void initIp2RegionDb() {
        String ip2regionDbPath = AppConfig.addressDbPath;
        if (AppConfig.addressEnabled && StringUtils.isNotEmpty(ip2regionDbPath)) {
            log.debug("=>>init ip2region db path:[{}]", ip2regionDbPath);
            RegionUtil.init(ip2regionDbPath);
        }
    }
    
    private String getConfigValue(final String key){
        return redisCache.get(CacheConstants.SYS_CONFIG_KEY + key);
    }

    private void customizeInitialization() {
        // 添加自定义初始化逻辑
        Map<String, AppStartedInitial> beans = SpringContextUtils.getBeans(AppStartedInitial.class);
        beans.values().forEach(AppStartedInitial::onAppStarted);
    }
}
