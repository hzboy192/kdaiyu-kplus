package cn.kdaiy.common.boot.config;

import org.apache.velocity.app.Velocity;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * velocity模板引擎配置
 *
 * @author: peng_hao
 * @date: 2025/1/14 11:22:15
 * @version: v1.0
 */
@Configuration
public class VelocityConfig {
    
    @Bean
    public VelocityEngine velocityEngine() {
        Properties props = new Properties();
        props.setProperty(Velocity.ENCODING_DEFAULT, "UTF-8");
        props.setProperty(Velocity.INPUT_ENCODING, "UTF-8");
        VelocityEngine velocityEngine = new VelocityEngine(props);
        velocityEngine.init();
        return velocityEngine;
    }
}
