package cn.kdaiy.msg.config;

import cn.kdaiy.common.boot.beans.RedisCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import javax.annotation.Resource;
import java.util.Properties;

/**
 * 邮箱配置
 *
 * @author: frn
 * @date: 2025/6/18 10:42:47
 * @version: v1.0
 */
@Configuration
public class EmailConfig {
    
    @Resource
    private RedisCache redisCache;
    
    public static String user;

    public static String host;

    public static String password;
    /**
     * 验证码有效期，单位：分钟，默认5分钟
     */
    public static int captchaExpireTime;
    
    @Bean
    public JavaMailSender emailService() {
        host = redisCache.getSysConfig("sys.mail.host");
        user = redisCache.getSysConfig("sys.mail.username");
        password = redisCache.getSysConfig("sys.mail.password");
        String protocol = redisCache.getSysConfig("sys.mail.protocol", "smtp");
        int port = redisCache.getSysConfig("sys.mail.port", 25);
        captchaExpireTime = redisCache.getSysConfig("sys.mail.captcha.expire-time", 5);

        return getJavaMailSender(port, protocol);
    }

    private static JavaMailSenderImpl getJavaMailSender(int port, String protocol) {
        JavaMailSenderImpl emailService = new JavaMailSenderImpl();
        emailService.setDefaultEncoding("UTF-8");
        emailService.setHost(host);
        emailService.setPort(port);
        emailService.setUsername(user);
        emailService.setPassword(password);
        emailService.setProtocol(protocol);
        // 待优化：参数列表配置到数据字典中，遍历放入properties中
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        emailService.setJavaMailProperties(properties);
        return emailService;
    }
}
